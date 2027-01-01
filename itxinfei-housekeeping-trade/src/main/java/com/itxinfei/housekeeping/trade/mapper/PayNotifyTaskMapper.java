package com.itxinfei.housekeeping.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.trade.model.domain.PayNotifyTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 业务回调重试任务 Mapper
 *
 * @author itxinfei（心飞为你飞）
 */
@Mapper
public interface PayNotifyTaskMapper extends BaseMapper<PayNotifyTask> {
}
