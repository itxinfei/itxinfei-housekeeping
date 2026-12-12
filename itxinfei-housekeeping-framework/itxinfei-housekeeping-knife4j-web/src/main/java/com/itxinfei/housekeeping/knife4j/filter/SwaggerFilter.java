package com.itxinfei.housekeeping.knife4j.filter;

import com.itxinfei.housekeeping.common.utils.IoUtils;
import com.itxinfei.housekeeping.knife4j.response.SwaggerTransformServletResponse;
import com.itxinfei.housekeeping.knife4j.utils.ResponseWrapper;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class SwaggerFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        if (((HttpServletRequest) servletRequest).getRequestURI().contains("/v2/api-docs")) {

            ResponseWrapper responseWrapper = new ResponseWrapper((HttpServletResponse) servletResponse);
            filterChain.doFilter(servletRequest, responseWrapper);
            responseWrapper.getResponseData();
            byte[] responseData = SwaggerTransformServletResponse.getBody(responseWrapper.getResponseData());
            IoUtils.write(servletResponse.getOutputStream(), false, responseData);
        } else {
            filterChain.doFilter(servletRequest, servletResponse);
        }

    }
}
