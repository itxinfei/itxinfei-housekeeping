package com.itxinfei.xfjz.mvc.config;

import com.itxinfei.xfjz.mvc.filter.InnerSignFilter;
import com.itxinfei.xfjz.mvc.filter.PackResultFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author itxinfei
 */
@Configuration
@Import({InnerSignFilter.class, PackResultFilter.class})
public class FilterConfiguration {
}
