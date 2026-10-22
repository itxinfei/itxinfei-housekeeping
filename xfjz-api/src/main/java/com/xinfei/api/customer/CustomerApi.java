package com.xinfei.api.customer;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(contextId = "customer", value = "xinfei-customer")
public interface CustomerApi {



}
