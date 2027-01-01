package com.itxinfei.housekeeping.foundations.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.foundations.model.domain.Operator;
import com.itxinfei.housekeeping.foundations.model.dto.OperatorAddDTO;

/**
 * <p>
 * 运营人员 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-06-29
 */
public interface IOperatorService extends IService<Operator> {

    /**
     * 根据名称查询运营人员
     *
     * @param username 名称
     * @return 运营人员
     */
    Operator findByUsername(String username);

    /**
     * 新增运营人员
     *
     * @param operatorAddDTO 运营人员新增模型
     */
    void add(OperatorAddDTO operatorAddDTO);
}
