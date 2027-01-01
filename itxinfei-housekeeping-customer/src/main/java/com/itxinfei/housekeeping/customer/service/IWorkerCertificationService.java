package com.itxinfei.housekeeping.customer.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.itxinfei.housekeeping.customer.model.domain.WorkerCertification;
import com.itxinfei.housekeeping.customer.model.dto.WorkerCertificationUpdateDTO;

/**
 * <p>
 * 服务人员认证信息表 服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-09-06
 */
public interface IWorkerCertificationService extends IService<WorkerCertification> {



    /**
     * 根据服务人员id更新
     *
     * @param workerCertificationUpdateDTO 服务人员认证更新模型
     */
    void updateById(WorkerCertificationUpdateDTO workerCertificationUpdateDTO);
}
