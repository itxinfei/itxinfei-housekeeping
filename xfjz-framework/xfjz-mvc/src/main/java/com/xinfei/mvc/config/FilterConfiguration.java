package com.xinfei.mvc.config;

import com.xinfei.mvc.filter.PackResultFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author itxinfei
 */
@Configuration
@Import(PackResultFilter.class)
public class FilterConfiguration {
}
