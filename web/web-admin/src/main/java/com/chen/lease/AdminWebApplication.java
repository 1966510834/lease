package com.chen.lease;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @description:WebAdmin启动类
 * @author: chen
 * @date: 2026/4/11 15:06
 */
@SpringBootApplication
@MapperScan("com.chen.lease.web.*.mapper")
@EnableScheduling  //开启定时任务
public class AdminWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminWebApplication.class, args);
    }
}
