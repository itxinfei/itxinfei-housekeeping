package com.itxinfei.housekeeping.api.foundations;

import com.itxinfei.housekeeping.api.foundations.dto.response.ServeAggregationResDTO;
import jakarta.validation.constraints.NotNull;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(contextId = "itxinfei-housekeeping-foundations", value = "itxinfei-housekeeping-foundations", path = "/foundations/inner/serve")
public interface ServeApi {

    @GetMapping("/{id}")
    ServeAggregationResDTO findById(@NotNull(message = "id不能为空") @PathVariable("id") Long id);

}
