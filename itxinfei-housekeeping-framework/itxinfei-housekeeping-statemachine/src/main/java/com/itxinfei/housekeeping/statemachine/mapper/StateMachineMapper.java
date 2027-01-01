package com.itxinfei.housekeeping.statemachine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.statemachine.model.StatePersister;
import org.apache.ibatis.annotations.Mapper;

/**
 * 状态持久化数据层
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/8/5 15:36
 **/
@Mapper
public interface StateMachineMapper extends BaseMapper<StatePersister> {
}
