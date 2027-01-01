package com.itxinfei.housekeeping.foundations.controller.operation;





import com.itxinfei.housekeeping.common.enums.EnableStatusEnum;

import com.itxinfei.housekeeping.common.model.PageResult;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServePageQueryReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServeBatchSaleReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.request.ServeUpsertReqDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeAggregationSimpleResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeBatchSaleResultResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeResDTO;

import com.itxinfei.housekeeping.foundations.model.dto.response.ServeSimpleResDTO;

import com.itxinfei.housekeeping.foundations.service.IServeService;

import com.itxinfei.housekeeping.foundations.service.ServeAggregationService;

import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Parameters;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;



import jakarta.annotation.Resource;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

import java.util.List;



/**

 * <p>

 * 前端控制器

 * </p>

 *

 * @author itxinfei（心飞为你飞）

 * @since 2023-07-03

 */

@Validated

@RestController("operationServeController")

@RequestMapping("/operation/serve")

@Tag(name = "运营端 - 区域服务相关接口")

public class ServeController {

    @Resource

    private IServeService serveService;

    @Resource

    private ServeAggregationService serveAggregationService;



    @PostMapping("/batch")

    @Operation(summary = "区域服务批量新增")

    public void add(@RequestBody List<ServeUpsertReqDTO> serveUpsertReqDTOList) {

        serveService.batchAdd(serveUpsertReqDTOList);

    }



    @PutMapping("/{id}")

    @Operation(summary = "区域服务价格修改")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true), @Parameter(name = "price", description = "价格", required = true)})

    public void update(@NotNull(message = "id不能为空") @PathVariable("id") Long id,

                       @NotNull(message = "价格不能为空") @RequestParam("price") Double price) {

        serveService.update(id, BigDecimal.valueOf(price));

    }



    @PutMapping("/onHot/{id}")

    @Operation(summary = "区域服务设置热门")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void onHot(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        serveService.changeHotStatus(id, EnableStatusEnum.ENABLE.getStatus());

    }



    @PutMapping("/offHot/{id}")

    @Operation(summary = "区域服务取消热门")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void offHot(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        serveService.changeHotStatus(id, EnableStatusEnum.DISABLE.getStatus());

    }



    @PutMapping("/onSale/{id}")

    @Operation(summary = "区域服务上架")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void onSale(@PathVariable("id") Long id) {

        serveService.onSale(id);



    }



    @PutMapping("/offSale/{id}")

    @Operation(summary = "区域服务下架")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void offSale(@PathVariable("id") Long id) {

        serveService.offSale(id);

    }

    @PutMapping("/toDraft/{id}")

    @Operation(summary = "区域服务撤回草稿（下架态改回草稿）")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void toDraft(@PathVariable("id") Long id) {

        serveService.toDraft(id);

    }

    @PutMapping("/batch-sale")

    @Operation(summary = "区域服务批量上下架（OP-SRV-008）")

    public ServeBatchSaleResultResDTO batchSale(@Validated @RequestBody ServeBatchSaleReqDTO req) {

        return serveService.batchSale(req);

    }



    @DeleteMapping("/{id}")

    @Operation(summary = "区域服务删除")

    @Parameters({@Parameter(name = "id", description = "服务id", required = true)})

    public void delete(@NotNull(message = "id不能为空") @PathVariable("id") Long id) {

        serveService.deleteById(id);

    }



    @GetMapping("/page")

    @Operation(summary = "区域服务分页查询")

    public PageResult<ServeResDTO> page(ServePageQueryReqDTO servePageQueryReqDTO) {

        return serveService.page(servePageQueryReqDTO);

    }

}

