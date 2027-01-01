package com.itxinfei.housekeeping.foundations.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.foundations.model.domain.Operator;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 运营人员 Mapper 接口
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-03
 */
public interface OperatorMapper extends BaseMapper<Operator> {

    @Select("select * from operator")
    List<Operator> queryAll();
}
