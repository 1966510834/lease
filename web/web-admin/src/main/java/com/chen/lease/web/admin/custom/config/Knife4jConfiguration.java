package com.chen.lease.web.admin.custom.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @description:Knife4j配置类
 * @author: chen
 * @date: 2026/4/11 15:26
 */
@Configuration
public class Knife4jConfiguration {

    /**
     * 自定义API文档
     * @return
     */
    @Bean
    public OpenAPI customOpenAPI() {

        // 设置文档信息
        return new OpenAPI().info(
                new Info()
                        .title("后台管理系统API")
                        .version("1.0")
                        .description("后台管理系统API"));
    }

    /**
     * 系统信息管理API文档
     * @return
     */
    @Bean
    public GroupedOpenApi systemAPI() {

        // 设置文档信息
        return GroupedOpenApi.builder().group("系统信息管理").
                // 设置路径匹配规则
                pathsToMatch(
                        "/admin/system/**"
                ).
                build();
    }

    /**
     * 后台登录管理API文档
     * @return
     */
    @Bean
    public GroupedOpenApi loginAPI() {

        return GroupedOpenApi.builder().group("后台登录管理").
                // 设置路径匹配规则
                pathsToMatch(
                        "/admin/login/**",
                        "/admin/info"
                ).
                build();
    }

    /**
     * 公寓信息管理API文档
     * @return
     */
    @Bean
    public GroupedOpenApi apartmentAPI() {

        return GroupedOpenApi.builder().group("公寓信息管理").
                pathsToMatch(
                        "/admin/apartment/**",
                        "/admin/room/**",
                        "/admin/label/**",
                        "/admin/facility/**",
                        "/admin/fee/**",
                        "/admin/attr/**",
                        "/admin/payment/**",
                        "/admin/region/**",
                        "/admin/term/**",
                        "/admin/file/**"
                ).build();
    }

    /**
     * 租赁信息管理API文档
     * @return
     */
    @Bean
    public GroupedOpenApi leaseAPI() {
        return GroupedOpenApi.builder().group("租赁信息管理").
                pathsToMatch(
                        "/admin/appointment/**",
                        "/admin/agreement/**"
                ).build();
    }

    /**
     * 平台用户管理API文档
     * @return
     */
    @Bean
    public GroupedOpenApi userAPI() {
        return GroupedOpenApi.builder().group("平台用户管理").
                pathsToMatch(
                        "/admin/user/**"
                ).build();
    }
}
