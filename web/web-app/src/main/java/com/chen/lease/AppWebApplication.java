package com.chen.lease;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @description:APP启动类
 * @author: chen
 * @date: 2026/4/16 09:58
 */
@SpringBootApplication
@EnableAsync  //开启异步操作
@MapperScan(basePackages = "com.chen.lease.web.app.mapper")
public class AppWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppWebApplication.class, args);
    }
}
