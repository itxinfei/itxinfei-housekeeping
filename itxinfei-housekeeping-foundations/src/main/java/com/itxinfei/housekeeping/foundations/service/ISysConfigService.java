package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.foundations.model.domain.ConfigChangeLog;
import com.itxinfei.housekeeping.foundations.model.domain.SysConfig;
import com.itxinfei.housekeeping.foundations.model.dto.request.SysConfigSaveReqDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.SysConfigResDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 系统配置服务（参数中心，需求文档 13）
 * <p>
 * 配置读取的唯一入口：对象级 → 城市级 → 平台级，命中即返回；
 * 本地缓存 TTL 60 秒兜底 + config-change 事件即时刷新（≤5 秒生效）。
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
public interface ISysConfigService {

    /**
     * 启动时登记配置项：将 ConfigKeyDefinition 中的约 45 个 key 种子到 sys_config（存在则跳过），
     * 必需 key 缺失则拒绝启动（fail fast）
     */
    void seedDefaults();

    /**
     * 读取原始字符串值（三级查找）
     *
     * @param key        配置键
     * @param cityCode   城市码（可为空）
     * @param objectId   对象id（可为空）
     * @param fallback   全部未命中时的兜底值（禁止静默用 0，调用方必须显式给出）
     * @return 配置值，未命中返回 fallback
     */
    String getString(String key, String cityCode, String objectId, String fallback);

    /**
     * 读取整型值
     */
    int getInt(String key, String cityCode, String objectId, int fallback);

    /**
     * 读取小数值
     */
    BigDecimal getDecimal(String key, String cityCode, String objectId, BigDecimal fallback);

    /**
     * 读取布尔值
     */
    boolean getBool(String key, String cityCode, String objectId, boolean fallback);

    /**
     * 运营端 - 配置项列表（按 key/中文名/域搜索，展示当前值、默认值、范围）
     *
     * @param keyword 搜索关键字（匹配 config_key 或 name_cn），可为空
     * @param cityCode 城市视图过滤，可为空（空则查平台级）
     */
    List<SysConfigResDTO> listForOperation(String keyword, String cityCode);

    /**
     * 运营端 - 保存配置（校验类型/范围/关联规则 + 写审计 + 发布变更事件，即时生效）
     */
    void save(SysConfigSaveReqDTO reqDTO);

    /**
     * 运营端 - 变更历史
     *
     * @param key 配置键，可为空（空则查全部）
     */
    List<ConfigChangeLog> listChangeLog(String key, Integer limit);

    /**
     * 运营端 - 一键回滚：将该 key 恢复为平台默认值
     */
    void rollback(String key, String cityCode, Long logId, String reason);

    /**
     * 内部接口 - 根据配置键与城市码批量读取（供其他服务经 Feign 调用）
     */
    List<SysConfigResDTO> listByKeys(List<String> keys, String cityCode);

    /**
     * 刷新本地缓存（收到 config-change 事件后调用）
     */
    void evictCache(String key, String cityCode);

    /**
     * 发布配置变更事件（Redis pub/sub，各服务订阅后刷新本地缓存）
     */
    void publishChangeEvent(String key, String cityCode);

    /**
     * 按 id 查询配置实体
     */
    SysConfig getById(Long id);
}
