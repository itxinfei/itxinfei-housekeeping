package com.itxinfei.housekeeping.orders.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.base.enums.ServeStatusEnum;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersServeMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;
import com.itxinfei.housekeeping.orders.base.service.INewbieCheckService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 新手期抽检判定实现（S4-B4）。
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
public class NewbieCheckServiceImpl implements INewbieCheckService {

    /** 新手基数配置键（前 N 单 100% 抽检） */
    private static final String KEY_NEWBIE_ORDER_COUNT = "cert.newbieOrderCount";
    /** 单次复核驳回延长单数配置键 */
    private static final String KEY_EXTEND_COUNT = "cert.newbieExtendCount";

    @Resource
    private OrdersServeMapper ordersServeMapper;
    @Resource
    private OrdersBaseConfigReader configReader;

    @Override
    public void markNewbieOrder(OrdersServe serve, boolean alreadySaved) {
        if (serve == null || serve.getServeProviderId() == null) {
            return;
        }
        String cityCode = serve.getCityCode();
        int newbieBase = configReader.getInt(KEY_NEWBIE_ORDER_COUNT, cityCode, 3);
        int extendCount = currentExtendCount(serve.getServeProviderId());

        long finished = countFinished(serve.getServeProviderId());
        // 已完成单数 < 新手基数 + 累计延长单数 → 新手单
        boolean newbie = newbieBase > 0 && finished < (long) newbieBase + extendCount;
        serve.setIsNewbieOrder(newbie ? 1 : 0);
        serve.setNewbieExtendCount(extendCount);

        if (!alreadySaved) {
            // 延长单数以服务单上累计值落库；延长通过 extendNewbieStage 统一累加
            return;
        }
        log.debug("新手单标记：provider={}, finished={}, base={}, extend={}, newbie={}",
                serve.getServeProviderId(), finished, newbieBase, extendCount, newbie);
    }

    @Override
    public long countFinished(Long serveProviderId) {
        LambdaQueryWrapper<OrdersServe> wrapper = Wrappers.<OrdersServe>lambdaQuery()
                .eq(OrdersServe::getServeProviderId, serveProviderId)
                .eq(OrdersServe::getServeStatus, ServeStatusEnum.SERVE_FINISHED.getStatus());
        return ordersServeMapper.selectCount(wrapper);
    }

    @Override
    public void extendNewbieStage(Long serveProviderId, String cityCode) {
        if (serveProviderId == null) {
            return;
        }
        int step = configReader.getInt(KEY_EXTEND_COUNT, cityCode, 3);
        if (step <= 0) {
            return;
        }
        // 在该服务者既有未完结服务单上累加延长单数；已完结单保留历史值，不改写
        // 不用 last("limit 1")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；改用 selectList 取首张
        OrdersServe current = ordersServeMapper.selectList(Wrappers.<OrdersServe>lambdaQuery()
                .eq(OrdersServe::getServeProviderId, serveProviderId)
                .ne(OrdersServe::getServeStatus, ServeStatusEnum.CANCLE.getStatus())
                .orderByDesc(OrdersServe::getCreateTime)).stream().findFirst().orElse(null);
        int base = current == null ? 0 : (current.getNewbieExtendCount() == null ? 0 : current.getNewbieExtendCount());
        int target = base + step;

        // 全量未完结单同步延长基数，保证后续判定口径一致
        ordersServeMapper.update(null, Wrappers.<OrdersServe>lambdaUpdate()
                .eq(OrdersServe::getServeProviderId, serveProviderId)
                .ne(OrdersServe::getServeStatus, ServeStatusEnum.CANCLE.getStatus())
                .set(OrdersServe::getNewbieExtendCount, target));
        log.info("新手期延长：provider={}, +{} 单，累计延长={}", serveProviderId, step, target);
    }

    /**
     * 取当前累计延长单数（取最近一条未完结服务单上的值）。
     */
    private int currentExtendCount(Long serveProviderId) {
        OrdersServe latest = ordersServeMapper.selectList(Wrappers.<OrdersServe>lambdaQuery()
                .eq(OrdersServe::getServeProviderId, serveProviderId)
                .ne(OrdersServe::getServeStatus, ServeStatusEnum.CANCLE.getStatus())
                .orderByDesc(OrdersServe::getCreateTime)).stream().findFirst().orElse(null);
        return latest == null || latest.getNewbieExtendCount() == null ? 0 : latest.getNewbieExtendCount();
    }
}
