package com.itxinfei.housekeeping.mvc.config;

import com.itxinfei.housekeeping.mvc.filter.InnerSignFilter;
import com.itxinfei.housekeeping.mvc.filter.PackResultFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author itxinfei（心飞为你飞）
 */
@Configuration
@Import({InnerSignFilter.class, PackResultFilter.class})
public class FilterConfiguration {
}
