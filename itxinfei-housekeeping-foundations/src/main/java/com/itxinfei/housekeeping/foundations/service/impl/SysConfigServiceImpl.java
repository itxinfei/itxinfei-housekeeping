package com.itxinfei.housekeeping.foundations.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.foundations.constants.ConfigKeyDefinition;
import com.itxinfei.housekeeping.foundations.constants.ConfigScopeType;
import com.itxinfei.housekeeping.foundations.mapper.ConfigChangeLogMapper;
import com.itxinfei.housekeeping.foundations.mapper.SysConfigMapper;
import com.itxinfei.housekeeping.foundations.model.domain.ConfigChangeLog;
import com.itxinfei.housekeeping.foundations.model.domain.SysConfig;
import com.itxinfei.housekeeping.foundations.model.dto.request.SysConfigSaveReqDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.SysConfigResDTO;
import com.itxinfei.housekeeping.foundations.service.ISysConfigService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统配置服务实现（参数中心，需求文档 13）
 * <p>
 * 三级查找：对象级 → 城市级 → 平台级，命中即返回；
 * 本地缓存 TTL 60 秒兜底；变更通过 Redis pub/sub `config-change` 频道即时刷新（≤5 秒生效）。
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Slf4j
@Service
public class SysConfigServiceImpl implements ISysConfigService {

    /** 本地缓存 TTL 兜底：订阅丢失时最迟 60 秒生效（需求文档 13 §4.1） */
    private static final long CACHE_TTL_MILLIS = 60_000L;

    /** Redis 变更事件频道 */
    public static final String CHANNEL_CONFIG_CHANGE = "config-change";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private SysConfigMapper sysConfigMapper;

    @Resource
    private ConfigChangeLogMapper configChangeLogMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedisConnectionFactory redisConnectionFactory;

    /** 本地缓存：cacheKey(configKey + '|' + cityCode + '|' + objectId) -> (value, loadTime)；value 为 null 表示该层级未配置 */
    private final Map<String, CacheEntry> localCache = new ConcurrentHashMap<>();

    private static final class CacheEntry {
        final String value;
        final long loadTime;

        CacheEntry(String value, long loadTime) {
            this.value = value;
            this.loadTime = loadTime;
        }
    }

    // ==================== 启动校验与种子 ====================

    @PostConstruct
    @Override
    public void seedDefaults() {
        for (ConfigKeyDefinition def : ConfigKeyDefinition.values()) {
            Long count = sysConfigMapper.selectCount(new LambdaQueryWrapper<SysConfig>()
                    .eq(SysConfig::getConfigKey, def.getKey())
                    .eq(SysConfig::getScopeType, expectedScope(def))
                    .apply("(scope_value is null or scope_value = '')"));
            if (count == null || count == 0) {
                boolean sensitiveChannel = ConfigKeyDefinition.SENSITIVE_CHANNEL_KEYS.contains(def.getKey());
                SysConfig config = SysConfig.builder()
                        .configKey(def.getKey())
                        // 渠道敏感配置落 CHANNEL 范围（13 §3.7），其余落平台级 GLOBAL
                        .scopeType(sensitiveChannel ? ConfigScopeType.CHANNEL : ConfigScopeType.GLOBAL)
                        .value(def.getDefaultValue())
                        .valueType(def.getValueType())
                        .defaultValue(def.getDefaultValue())
                        .minValue(def.getMinValue())
                        .maxValue(def.getMaxValue())
                        .enumOptions(ConfigKeyDefinition.ENUM_OPTIONS.getOrDefault(def.getKey(), null) == null
                                ? null : toJson(ConfigKeyDefinition.ENUM_OPTIONS.get(def.getKey())))
                        .unit(def.getUnit())
                        .nameCn(def.getNameCn())
                        .description(def.getDescription())
                        .sensitive(sensitiveChannel)
                        .status(1)
                        .createTime(LocalDateTime.now())
                        .build();
                sysConfigMapper.insert(config);
                log.info("[参数中心] 登记配置项 {} = {}", def.getKey(),
                        sensitiveChannel ? "****" : def.getDefaultValue());
            }
        }
        // 必需 key 全部存在，缺失则拒绝启动（fail fast，需求文档 13 §4.3）
        for (ConfigKeyDefinition def : ConfigKeyDefinition.values()) {
            Long count = sysConfigMapper.selectCount(new LambdaQueryWrapper<SysConfig>()
                    .eq(SysConfig::getConfigKey, def.getKey())
                    .eq(SysConfig::getScopeType, expectedScope(def)));
            if (count == null || count == 0) {
                throw new CommonException("必需配置项缺失：" + def.getKey() + "，拒绝启动");
            }
        }
        subscribeChangeEvent();
    }

    /**
     * 该 key 的登记范围：渠道敏感 key 落 CHANNEL，其余落 GLOBAL（种子与启动校验必须用同一口径）
     */
    private String expectedScope(ConfigKeyDefinition def) {
        return ConfigKeyDefinition.SENSITIVE_CHANNEL_KEYS.contains(def.getKey())
                ? ConfigScopeType.CHANNEL : ConfigScopeType.GLOBAL;
    }

    private String toJson(List<String> options) {
        try {
            return OBJECT_MAPPER.writeValueAsString(options);
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== 读取（三级查找） ====================

    @Override
    public String getString(String key, String cityCode, String objectId, String fallback) {
        String cacheKey = cacheKey(key, cityCode, objectId);
        CacheEntry entry = localCache.get(cacheKey);
        long now = System.currentTimeMillis();
        if (entry != null && now - entry.loadTime < CACHE_TTL_MILLIS) {
            return entry.value != null ? entry.value : fallback;
        }
        String value = lookup(key, cityCode, objectId);
        localCache.put(cacheKey, new CacheEntry(value, now));
        return value != null ? value : fallback;
    }

    @Override
    public int getInt(String key, String cityCode, String objectId, int fallback) {
        String value = getString(key, cityCode, objectId, null);
        return value == null ? fallback : Integer.parseInt(value.trim());
    }

    @Override
    public BigDecimal getDecimal(String key, String cityCode, String objectId, BigDecimal fallback) {
        String value = getString(key, cityCode, objectId, null);
        return value == null ? fallback : new BigDecimal(value.trim());
    }

    @Override
    public boolean getBool(String key, String cityCode, String objectId, boolean fallback) {
        String value = getString(key, cityCode, objectId, null);
        return value == null ? fallback : Boolean.parseBoolean(value.trim());
    }

    /**
     * 三级查找：OBJECT → CITY → GLOBAL，命中即返回；三级都没有返回 null 并告警（业务方给 fallback）
     */
    private String lookup(String key, String cityCode, String objectId) {
        String value = selectValue(key, ConfigScopeType.OBJECT, objectId);
        if (value != null) {
            return value;
        }
        value = selectValue(key, ConfigScopeType.CITY, cityCode);
        if (value != null) {
            return value;
        }
        value = selectValue(key, ConfigScopeType.GLOBAL, null);
        if (value == null) {
            log.warn("[参数中心] 配置项在所有层级均未命中：key={}, cityCode={}, objectId={}，调用方应使用显式兜底值", key, cityCode, objectId);
        }
        return value;
    }

    private String selectValue(String key, String scopeType, String scopeValue) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key)
                .eq(SysConfig::getScopeType, scopeType)
                .eq(SysConfig::getStatus, 1);
        boolean hasScope = scopeValue != null && !scopeValue.isBlank();
        if (hasScope) {
            wrapper.eq(SysConfig::getScopeValue, scopeValue);
        } else {
            wrapper.and(w -> w.isNull(SysConfig::getScopeValue).or().eq(SysConfig::getScopeValue, ""));
        }
        // 不加 last("limit 1")：全局 PaginationInnerInterceptor 会再追加一个 LIMIT，
        // 与手写 limit 叠加成 "limit 1 LIMIT 2" 触发 MySQL 语法错误
        SysConfig config = sysConfigMapper.selectOne(wrapper);
        return config == null ? null : config.getValue();
    }

    // ==================== 运营端管理 ====================

    @Override
    public List<SysConfigResDTO> listForOperation(String keyword, String cityCode) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getStatus, 1)
                .orderByAsc(SysConfig::getConfigKey);
        boolean byCity = cityCode != null && !cityCode.isBlank();
        if (byCity) {
            // 城市视图：平台级 + 该城市覆盖项
            wrapper.and(w -> w
                    .eq(SysConfig::getScopeType, ConfigScopeType.GLOBAL)
                    .or(o -> o.eq(SysConfig::getScopeType, ConfigScopeType.CITY).eq(SysConfig::getScopeValue, cityCode)));
        } else {
            wrapper.eq(SysConfig::getScopeType, ConfigScopeType.GLOBAL);
        }
        if (keyword != null && !keyword.isBlank()) {
            String like = keyword.trim();
            wrapper.and(w -> w.like(SysConfig::getConfigKey, like).or().like(SysConfig::getNameCn, like));
        }
        List<SysConfig> list = sysConfigMapper.selectList(wrapper);
        List<SysConfigResDTO> result = new ArrayList<>();
        for (SysConfig config : list) {
            SysConfigResDTO dto = toResDTO(config);
            result.add(dto);
        }
        return result;
    }

    private SysConfigResDTO toResDTO(SysConfig config) {
        SysConfigResDTO dto = BeanUtils.toBean(config, SysConfigResDTO.class);
        dto.setUpdateTime(config.getUpdateTime() == null ? null : config.getUpdateTime().format(DATE_TIME_FORMATTER));
        // 敏感配置不回显明文（需求文档 13 AC-CFG-008）
        if (Boolean.TRUE.equals(config.getSensitive()) && config.getValue() != null && !config.getValue().isBlank()) {
            dto.setValue(mask(config.getValue()));
        }
        return dto;
    }

    private String mask(String value) {
        if (value.length() <= 4) {
            return "****";
        }
        return value.substring(0, 2) + "****" + value.substring(value.length() - 2);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysConfigSaveReqDTO reqDTO) {
        String key = reqDTO.getConfigKey().trim();
        String scopeType = reqDTO.getScopeType().trim();
        String scopeValue = normalizeScope(reqDTO.getScopeValue());
        String newValue = reqDTO.getValue().trim();

        // 1. key 必须在清单内（禁止凭空造 key）
        ConfigKeyDefinition def = Arrays.stream(ConfigKeyDefinition.values())
                .filter(d -> d.getKey().equals(key))
                .findFirst()
                .orElseThrow(() -> new CommonException("未登记的配置键：" + key));

        // 2. 范围校验：类型 + 数值区间 + 枚举（保存即拦截，需求文档 13 §5.2）
        validateValue(def, newValue);

        SysConfig existing = selectOneByKeyScope(key, scopeType, scopeValue);
        String oldValue = existing == null ? null : existing.getValue();

        // 3. 关联校验（跨字段）
        validateCrossRules(key, scopeType, scopeValue, newValue);

        LocalDateTime now = LocalDateTime.now();
        if (existing == null) {
            existing = SysConfig.builder()
                    .configKey(key)
                    .scopeType(scopeType)
                    .scopeValue(scopeValue)
                    .valueType(def.getValueType())
                    .defaultValue(def.getDefaultValue())
                    .minValue(def.getMinValue())
                    .maxValue(def.getMaxValue())
                    .nameCn(def.getNameCn())
                    .description(def.getDescription())
                    .sensitive(false)
                    .status(1)
                    .createTime(now)
                    .build();
        }
        existing.setValue(newValue);
        existing.setUpdateBy(currentUserId());
        existing.setUpdateTime(now);
        if (existing.getId() == null) {
            sysConfigMapper.insert(existing);
        } else {
            sysConfigMapper.updateById(existing);
        }

        // 4. 写审计日志
        writeChangeLog(key, scopeType, scopeValue, oldValue, newValue, reqDTO.getReason(), now);

        // 5. 失效本地缓存 + 发布变更事件（≤5 秒生效）
        evictCache(key, scopeValue);
        publishChangeEvent(key, scopeValue);
    }

    private SysConfig selectOneByKeyScope(String key, String scopeType, String scopeValue) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key)
                .eq(SysConfig::getScopeType, scopeType);
        if (scopeValue == null || scopeValue.isBlank()) {
            wrapper.and(w -> w.isNull(SysConfig::getScopeValue).or().eq(SysConfig::getScopeValue, ""));
        } else {
            wrapper.eq(SysConfig::getScopeValue, scopeValue);
        }
        return sysConfigMapper.selectOne(wrapper);
    }

    private void validateValue(ConfigKeyDefinition def, String newValue) {
        switch (def.getValueType()) {
            case "INT" -> {
                int v = parseNumber(newValue, def.getKey()).intValue();
                checkRange(v, def, def.getKey());
            }
            case "DECIMAL" -> checkRange(parseNumber(newValue, def.getKey()).doubleValue(), def, def.getKey());
            case "BOOL" -> {
                if (!"true".equalsIgnoreCase(newValue) && !"false".equalsIgnoreCase(newValue)) {
                    throw new CommonException(def.getKey() + " 必须为 true/false");
                }
            }
            case ConfigKeyDefinition.VALUE_TYPE_ENUM -> {
                List<String> options = ConfigKeyDefinition.ENUM_OPTIONS.get(def.getKey());
                if (options != null && !options.contains(newValue)) {
                    throw new CommonException(def.getKey() + " 合法取值：" + options);
                }
            }
            default -> {
                if (newValue.isBlank()) {
                    throw new CommonException(def.getKey() + " 不能为空");
                }
            }
        }
    }

    private BigDecimal parseNumber(String value, String key) {
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new CommonException(key + " 必须为数值，当前值：" + value);
        }
    }

    private void checkRange(double v, ConfigKeyDefinition def, String key) {
        if (def.getMinValue() != null && v < Double.parseDouble(def.getMinValue())) {
            throw new CommonException(key + " 不能小于 " + def.getMinValue());
        }
        if (def.getMaxValue() != null && v > Double.parseDouble(def.getMaxValue())) {
            throw new CommonException(key + " 不能大于 " + def.getMaxValue());
        }
    }

    /** 关联校验（需求文档 13 §5.2 第 3 条） */
    private void validateCrossRules(String key, String scopeType, String scopeValue, String newValue) {
        if (key.equals(ConfigKeyDefinition.SEIZE_DIVERT_INTERVAL_MINUTES.getKey())) {
            int divert = Integer.parseInt(newValue);
            int timeout = getInt(ConfigKeyDefinition.SEIZE_TIMEOUT_MINUTES.getKey(), scopeValue, null,
                    Integer.parseInt(ConfigKeyDefinition.SEIZE_TIMEOUT_MINUTES.getDefaultValue()));
            if (divert < timeout) {
                throw new CommonException("seize.divertIntervalMinutes 必须 ≥ seize.timeoutMinutes（当前 " + timeout + "）");
            }
        }
        if (key.equals(ConfigKeyDefinition.DISPATCH_PER_ROUND_COUNT.getKey())) {
            int perRound = Integer.parseInt(newValue);
            int candidate = getInt(ConfigKeyDefinition.DISPATCH_CANDIDATE_SIZE.getKey(), scopeValue, null,
                    Integer.parseInt(ConfigKeyDefinition.DISPATCH_CANDIDATE_SIZE.getDefaultValue()));
            if (perRound > candidate) {
                throw new CommonException("dispatch.perRoundCount 必须 ≤ dispatch.candidateSize（当前 " + candidate + "）");
            }
        }
        if (key.equals(ConfigKeyDefinition.DISPATCH_RADIUS_SEARCH_HARD_LIMIT_KM.getKey())) {
            int hardLimit = Integer.parseInt(newValue);
            int staff = getInt(ConfigKeyDefinition.DISPATCH_RADIUS_STAFF_KM.getKey(), scopeValue, null,
                    Integer.parseInt(ConfigKeyDefinition.DISPATCH_RADIUS_STAFF_KM.getDefaultValue()));
            int institution = getInt(ConfigKeyDefinition.DISPATCH_RADIUS_INSTITUTION_KM.getKey(), scopeValue, null,
                    Integer.parseInt(ConfigKeyDefinition.DISPATCH_RADIUS_INSTITUTION_KM.getDefaultValue()));
            if (hardLimit < Math.max(staff, institution)) {
                throw new CommonException("dispatch.radius.searchHardLimitKm 必须 ≥ max(个体半径 " + staff + ", 机构半径 " + institution + ")");
            }
        }
        if (key.equals(ConfigKeyDefinition.COMMON_PAGE_MAX_SIZE.getKey())) {
            int maxSize = Integer.parseInt(newValue);
            if (maxSize > 500) {
                throw new CommonException("common.page.maxSize 不能超过 500");
            }
        }
    }

    private void writeChangeLog(String key, String scopeType, String scopeValue,
                                String oldValue, String newValue, String reason, LocalDateTime now) {
        CurrentUserInfo user = null;
        try {
            user = UserContext.currentUser();
        } catch (Exception ignored) {
            // 定时任务/内部调用无用户上下文
        }
        ConfigChangeLog changeLog = ConfigChangeLog.builder()
                .configKey(key)
                .scopeType(scopeType)
                .scopeValue(scopeValue)
                .oldValue(oldValue)
                .newValue(newValue)
                .operatorId(user == null ? null : user.getId())
                .operatorName(user == null || user.getName() == null || user.getName().isBlank() ? "system" : user.getName())
                .reason(reason)
                .clientIp(null)
                .effectiveAt(now)
                .createTime(now)
                .build();
        configChangeLogMapper.insert(changeLog);
    }

    // ==================== 历史 / 回滚 ====================

    @Override
    public List<ConfigChangeLog> listChangeLog(String key, Integer limit) {
        LambdaQueryWrapper<ConfigChangeLog> wrapper = new LambdaQueryWrapper<>();
        if (key != null && !key.isBlank()) {
            wrapper.eq(ConfigChangeLog::getConfigKey, key.trim());
        }
        wrapper.orderByDesc(ConfigChangeLog::getCreateTime);
        // 不用 last("limit N")：与分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        int maxRows = limit == null || limit <= 0 ? 100 : Math.min(limit, 500);
        List<ConfigChangeLog> logs = configChangeLogMapper.selectList(wrapper)
                .stream().limit(maxRows).collect(java.util.stream.Collectors.toList());
        logs.sort(Comparator.comparing(ConfigChangeLog::getCreateTime).reversed());
        return logs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollback(String key, String cityCode, Long logId, String reason) {
        String oldValue;
        // 优先按指定日志回滚到其旧值；否则回滚到平台默认值
        String targetValue = null;
        if (logId != null) {
            ConfigChangeLog changeLog = configChangeLogMapper.selectById(logId);
            if (changeLog == null) {
                throw new CommonException("变更记录不存在：" + logId);
            }
            key = changeLog.getConfigKey();
            oldValue = changeLog.getOldValue();
            targetValue = oldValue;
        } else {
            oldValue = getString(key, cityCode, null, null);
        }
        final String finalKey = key;
        if (targetValue == null) {
            ConfigKeyDefinition def = Arrays.stream(ConfigKeyDefinition.values())
                    .filter(d -> d.getKey().equals(finalKey))
                    .findFirst()
                    .orElseThrow(() -> new CommonException("未登记的配置键：" + finalKey));
            targetValue = def.getDefaultValue();
        }
        SysConfigSaveReqDTO saveReqDTO = new SysConfigSaveReqDTO();
        saveReqDTO.setConfigKey(key);
        saveReqDTO.setScopeType(cityCode != null && !cityCode.isBlank() ? ConfigScopeType.CITY : ConfigScopeType.GLOBAL);
        saveReqDTO.setScopeValue(cityCode);
        saveReqDTO.setValue(targetValue);
        saveReqDTO.setReason("一键回滚" + (reason == null || reason.isBlank() ? "" : "：" + reason));
        save(saveReqDTO);
    }

    // ==================== 内部读取与缓存刷新 ====================

    @Override
    public List<SysConfigResDTO> listByKeys(List<String> keys, String cityCode) {
        List<SysConfigResDTO> result = new ArrayList<>();
        for (String key : keys) {
            SysConfigResDTO dto = new SysConfigResDTO();
            dto.setConfigKey(key);
            String value = getString(key, cityCode, null, null);
            dto.setValue(value);
            result.add(dto);
        }
        return result;
    }

    @Override
    public void evictCache(String key, String cityCode) {
        String prefix = key + "|";
        localCache.keySet().removeIf(cacheKey -> cacheKey.startsWith(prefix)
                || cacheKey.startsWith(key + "|" + cityCode + "|"));
    }

    @Override
    public void publishChangeEvent(String key, String cityCode) {
        try {
            String payload = key + "|" + (cityCode == null ? "" : cityCode);
            stringRedisTemplate.convertAndSend(CHANNEL_CONFIG_CHANGE, payload);
        } catch (Exception e) {
            // 发布失败不影响保存，靠本地缓存 TTL 兜底
            log.warn("[参数中心] 发布变更事件失败，最迟 60 秒生效：key={}", key, e);
        }
    }

    /** 订阅 config-change 频道，收到事件即失效本地缓存（需求文档 13 §4.1） */
    private void subscribeChangeEvent() {
        try {
            RedisMessageListenerContainer container = new RedisMessageListenerContainer();
            container.setConnectionFactory(redisConnectionFactory);
            container.addMessageListener((message, pattern) -> {
                String payload = new String(message.getBody());
                String[] parts = payload.split("\\|", -1);
                evictCache(parts[0], parts.length > 1 ? parts[1] : null);
                log.info("[参数中心] 收到变更事件，缓存已失效：{}", payload);
            }, new ChannelTopic(CHANNEL_CONFIG_CHANGE));
            container.afterPropertiesSet();
            container.start();
        } catch (Exception e) {
            log.warn("[参数中心] 订阅变更事件失败，仅靠本地缓存 TTL 60 秒兜底", e);
        }
    }

    @Override
    public SysConfig getById(Long id) {
        return sysConfigMapper.selectById(id);
    }

    private String cacheKey(String key, String cityCode, String objectId) {
        return key + "|" + (cityCode == null ? "" : cityCode) + "|" + (objectId == null ? "" : objectId);
    }

    private String normalizeScope(String scopeValue) {
        if (scopeValue == null || scopeValue.isBlank()) {
            return null;
        }
        return scopeValue.trim();
    }

    private Long currentUserId() {
        try {
            return UserContext.currentUserId();
        } catch (Exception e) {
            return null;
        }
    }

}
