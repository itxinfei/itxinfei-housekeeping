package com.itxinfei.housekeeping.foundations.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.itxinfei.housekeeping.es.core.ElasticSearchTemplate;
import com.itxinfei.housekeeping.foundations.constants.IndexConstants;
import com.itxinfei.housekeeping.foundations.model.domain.ServeAggregation;
import com.itxinfei.housekeeping.foundations.model.domain.ServeSync;
import com.itxinfei.housekeeping.foundations.service.EsReconciliationService;
import com.itxinfei.housekeeping.foundations.service.IServeSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ES 搜索索引对账补偿实现（GAP-FD-004）
 *
 * <p>真源为库表 {@code serve_sync}；补偿动作：缺失补推、幽灵删除、字段漂移覆盖更新。
 * 数量受 {@code xinfei.job.es-reconcile.batch} 限制，单轮兜底，避免一次性全量压垮 ES。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
public class EsReconciliationServiceImpl implements EsReconciliationService {

    @Resource
    private IServeSyncService serveSyncService;
    @Resource
    private ElasticSearchTemplate elasticSearchTemplate;
    @Resource
    private ElasticsearchClient client;

    /**
     * 单轮对账处理上限（DB 侧与 ES 侧各取前 N 条比对）
     */
    @Value("${xinfei.job.es-reconcile.batch:1000}")
    private Integer batchSize;

    @Override
    public Map<String, Integer> reconcile() {
        Map<String, Integer> result = new HashMap<>();
        int missing = 0;
        int ghost = 0;
        int drift = 0;
        int diff = 0;

        // 1. 库表真源全量（分批兜底，超出上限只记差异不处理）
        List<ServeSync> dbList = serveSyncService.list();
        if (CollUtil.isEmpty(dbList)) {
            log.warn("ES 对账：serve_sync 库表为空，跳过");
            result.put("missing", 0);
            result.put("ghost", 0);
            result.put("drift", 0);
            result.put("diff", 0);
            return result;
        }
        Map<Long, ServeSync> dbMap = dbList.stream()
                .collect(Collectors.toMap(ServeSync::getId, s -> s, (a, b) -> a));

        // 2. 取 ES 现有文档 id 与文档内容
        List<ServeAggregation> esList = searchAllFromEs();
        Map<Long, ServeAggregation> esMap = esList.stream()
                .filter(e -> e.getId() != null)
                .collect(Collectors.toMap(ServeAggregation::getId, e -> e, (a, b) -> a));

        Set<Long> dbIds = dbMap.keySet();
        Set<Long> esIds = esMap.keySet();

        // 3. DB 有、ES 无：补推（缺失补偿）
        List<ServeSync> missingDocs = dbIds.stream()
                .filter(id -> !esIds.contains(id))
                .limit(batchSize)
                .map(dbMap::get)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(missingDocs)) {
            List<ServeAggregation> toInsert = BeanUtil.copyToList(missingDocs, ServeAggregation.class);
            Boolean ok = elasticSearchTemplate.opsForDoc().batchUpsert(IndexConstants.SERVE, toInsert);
            if (Boolean.TRUE.equals(ok)) {
                missing = missingDocs.size();
            } else {
                diff += missingDocs.size();
                log.error("ES 对账：缺失文档批量补推失败，数量={}", missingDocs.size());
            }
        }

        // 4. ES 有、DB 无：删除幽灵文档
        List<Long> ghostIds = esIds.stream()
                .filter(id -> !dbIds.contains(id))
                .limit(batchSize)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(ghostIds)) {
            Boolean ok = elasticSearchTemplate.opsForDoc().batchDelete(IndexConstants.SERVE, ghostIds);
            ghost = Boolean.TRUE.equals(ok) ? ghostIds.size() : 0;
            if (!Boolean.TRUE.equals(ok)) {
                diff += ghostIds.size();
                log.error("ES 对账：幽灵文档批量删除失败，数量={}", ghostIds.size());
            }
        }

        // 5. 双方都在：关键字段漂移比对，漂移按库覆盖更新
        List<ServeSync> driftDocs = new ArrayList<>();
        for (Long id : dbIds) {
            ServeAggregation esDoc = esMap.get(id);
            if (esDoc == null) {
                continue;
            }
            ServeSync dbDoc = dbMap.get(id);
            if (isDrift(dbDoc, esDoc)) {
                driftDocs.add(dbDoc);
            }
        }
        if (CollUtil.isNotEmpty(driftDocs)) {
            List<ServeAggregation> toUpdate = BeanUtil.copyToList(driftDocs, ServeAggregation.class);
            Boolean ok = elasticSearchTemplate.opsForDoc().batchUpsert(IndexConstants.SERVE, toUpdate);
            drift = Boolean.TRUE.equals(ok) ? driftDocs.size() : 0;
            if (!Boolean.TRUE.equals(ok)) {
                diff += driftDocs.size();
                log.error("ES 对账：漂移文档批量覆盖失败，数量={}", driftDocs.size());
            }
        }

        // 6. 超上限未处理的记录计入差异（人工/下轮兜底）
        diff += Math.max(0, dbList.size() - batchSize) + Math.max(0, esList.size() - batchSize);

        result.put("missing", missing);
        result.put("ghost", ghost);
        result.put("drift", drift);
        result.put("diff", diff);
        log.info("ES 对账完成：DB={} ES={} 补推={} 删幽灵={} 覆盖漂移={} 待处理差异={}",
                dbList.size(), esList.size(), missing, ghost, drift, diff);
        return result;
    }

    /**
     * 关键字段漂移判定：价格、服务项/类型 id、城市、热门、排序、名称/图片任一不一致即视为漂移。
     */
    private boolean isDrift(ServeSync db, ServeAggregation es) {
        return !eq(db.getPrice(), es.getPrice())
                || !eq(db.getServeItemId(), es.getServeItemId())
                || !eq(db.getServeTypeId(), es.getServeTypeId())
                || !eq(db.getCityCode(), es.getCityCode())
                || !eq(db.getIsHot(), es.getIsHot())
                || !eq(db.getServeItemSortNum(), es.getServeItemSortNum())
                || !eq(db.getServeTypeSortNum(), es.getServeTypeSortNum())
                || !eq(db.getServeItemName(), es.getServeItemName())
                || !eq(db.getServeTypeName(), es.getServeTypeName())
                || !eq(db.getServeItemImg(), es.getServeItemImg())
                || !eq(db.getDetailImg(), es.getDetailImg());
    }

    private boolean eq(Object a, Object b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        if (a instanceof BigDecimal && b instanceof BigDecimal) {
            return ((BigDecimal) a).compareTo((BigDecimal) b) == 0;
        }
        return a.equals(b);
    }

    /**
     * 检索 ES 索引现有文档（match_all，取前 batchSize 条）。
     */
    private List<ServeAggregation> searchAllFromEs() {
        try {
            SearchRequest request = new SearchRequest.Builder()
                    .index(IndexConstants.SERVE)
                    .query(q -> q.matchAll(m -> m))
                    .size(batchSize)
                    .build();
            SearchResponse<ServeAggregation> response = client.search(request, ServeAggregation.class);
            if (response == null || response.hits().hits() == null) {
                return Collections.emptyList();
            }
            List<ServeAggregation> list = new ArrayList<>();
            for (Hit<ServeAggregation> hit : response.hits().hits()) {
                if (hit.source() != null) {
                    list.add(hit.source());
                }
            }
            return list;
        } catch (IOException e) {
            log.error("ES 对账：检索索引现有文档失败 index={}", IndexConstants.SERVE, e);
            return Collections.emptyList();
        }
    }
}
