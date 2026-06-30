package com.sky.config;

import com.sky.interceptor.JwtTokenInterceptor;
import com.sky.interceptor.SubmitTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

        @Autowired
        private JwtTokenInterceptor jwtTokenInterceptor;

        @Autowired
        private SubmitTokenInterceptor submitTokenInterceptor;

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
                // JWT 认证拦截器
                registry.addInterceptor(jwtTokenInterceptor)
                                .addPathPatterns(
                                                "/admin/**",
                                                "/user/**",
                                                "/common/**")
                        .excludePathPatterns(
                                "/admin/employee/login",
                                "/user/user/login",
                                "/user/user/register",
                                "/common/payment/notify");

                // 防重复提交拦截器（只针对下单接口）
                registry.addInterceptor(submitTokenInterceptor)
                                .addPathPatterns(
                                                "/common/order/submit",
                                                "/common/order/buy");
        }
}
