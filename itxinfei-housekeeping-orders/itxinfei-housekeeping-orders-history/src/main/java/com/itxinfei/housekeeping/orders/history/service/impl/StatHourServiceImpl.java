package com.itxinfei.housekeeping.orders.history.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itxinfei.housekeeping.common.utils.DateUtils;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.history.model.domain.StatDay;
import com.itxinfei.housekeeping.orders.history.model.domain.StatHour;
import com.itxinfei.housekeeping.orders.history.mapper.StatHourMapper;
import com.itxinfei.housekeeping.orders.history.service.IHistoryOrdersSyncService;
import com.itxinfei.housekeeping.orders.history.service.IStatHourService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.orders.history.mapper.StatHourMapper;
import com.itxinfei.housekeeping.orders.history.model.domain.StatHour;
import com.itxinfei.housekeeping.orders.history.service.IStatHourService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 小时统计表 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-21
 */
@Service
public class StatHourServiceImpl extends ServiceImpl<StatHourMapper, StatHour> implements IStatHourService {
    /** 归档回看天数配置键（GAP-CFG-001），未命中兜底 90 天 */
    private static final String ARCHIVE_AFTER_DAYS_KEY = "order.archive.afterDays";
    private static final int ARCHIVE_AFTER_DAYS_FALLBACK = 90;

    @Resource
    private IHistoryOrdersSyncService historyOrdersSyncService;
    @Resource
    private OrdersBaseConfigReader configReader;
    /**
     * 根据id范围查询统计数据
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return 统计数据
     */
    @Override
    public List<StatHour> queryListByIdRange(Long minId, Long maxId) {
        LambdaQueryWrapper<StatHour> queryWrapper = Wrappers.<StatHour>lambdaQuery()
                .between(StatHour::getId, minId, maxId)
                .orderByAsc(StatHour::getId);
        return baseMapper.selectList(queryWrapper);
    }


    @Override
    public void statAndSaveData() {
        // 1.数据统计（回看天数走参数中心 order.archive.afterDays，GAP-CFG-001）
        int afterDays = configReader.getInt(ARCHIVE_AFTER_DAYS_KEY, null, ARCHIVE_AFTER_DAYS_FALLBACK);
        LocalDateTime statDayLocalDateTime = DateUtils.now().minusDays(afterDays);
        long statDayTime = DateUtils.getFormatDate(statDayLocalDateTime, "yyyMMdd");
        // 统计数据
        List<StatHour> statForHour = historyOrdersSyncService.statForHour((int) statDayTime);
        // 2.数据保存
        saveOrUpdateBatch(statForHour,500);
    }
}
