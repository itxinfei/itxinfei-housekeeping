package com.itxinfei.housekeeping.customer.controller.operation;



import cn.hutool.core.bean.BeanUtil;

import com.itxinfei.housekeeping.customer.model.dto.response.WorkerCertificationResDTO;

import com.itxinfei.housekeeping.customer.service.IWorkerCertificationService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;



import jakarta.annotation.Resource;



/**

 * @author itxinfei（心飞为你飞）

 */

@RestController("operationWorkerCertificationController")

@RequestMapping("/operation/worker-certification")

@Tag(name = "运营端 - 服务人员认证信息相关接口")

public class WorkerCertificationController {



    @Resource

    private IWorkerCertificationService workerCertificationService;



    @GetMapping("/{id}")

    @Operation(summary = "根据服务人员id查询认证信息")

    public WorkerCertificationResDTO queryById(@PathVariable("id") Long id) {

        return BeanUtil.toBean(workerCertificationService.getById(id), WorkerCertificationResDTO.class);

    }

}

