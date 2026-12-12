package com.itxinfei.housekeeping.api.customer;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(contextId = "customer", value = "itxinfei-housekeeping-customer")
public interface CustomerApi {



}
