package com.chen.lease.web.admin.custom.config;

import com.chen.lease.web.admin.custom.converter.StringToBaseEnumConverter;
import com.chen.lease.web.admin.custom.converter.StringToItemConverter;
import com.chen.lease.web.admin.custom.interceptor.AuthenticationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @description:实现WebMvcConfigurer，用于对WebMvc进行配置。
 *          如：注册拦截器、注册类型转换（Converter）等
 * @author: chen
 * @date: 2026/4/11 19:22
 */
@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {


//已弃用
//    @Autowired
//    private StringToItemConverter stringToItemConverter;


    @Autowired
    private StringToBaseEnumConverter stringToBaseEnumConverter;


    @Autowired
    private AuthenticationInterceptor authenticationInterceptor;

    /**
     * 注册类型转换器
     * @param registry 注册器
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        //已弃用
        //registry.addConverter(this.stringToItemConverter);


        registry.addConverterFactory(this.stringToBaseEnumConverter);
    }


    /**
     * 注册拦截器
     * @param registry 注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this.authenticationInterceptor).
                //设置对哪些请求进行拦截
                    //对登录之后的请求进行拦截，**代表所有层级的所有请求
                addPathPatterns("/admin/**").
                //设置对哪些请求不进行拦截(获取图形验证码和登录请求)
                    //对登录之前的请求不进行拦截
                excludePathPatterns("/admin/login/**");
    }
}
