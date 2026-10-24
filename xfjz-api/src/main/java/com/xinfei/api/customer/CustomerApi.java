package com.xinfei.api.customer;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(contextId = "customer", value = "xfjz-customer")
public interface CustomerApi {



}
