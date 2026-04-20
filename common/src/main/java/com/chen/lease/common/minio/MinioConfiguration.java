package com.chen.lease.common.minio;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * @description:Minio配置类
 *
 *    当前类中，对于minio用到的端点、用户名、密码、桶名信息，均通过配置文件获取
 *
 *    获取方式：
 *      第一种：通过@Value("${minio.endpoint}")获取
 *
 *   ⭐第二种：通过配置参数类获取
 *          步骤：
 *          1、在当前包下创建一个配置参数类：MinioProperties
 *          2、在配置参数类上标注@ConfigurationProperties(prefix = "minio")
 *                      prefix：指定配置文件中，当前配置参数类的配置前缀
 *             当前注解要生效，
 *                  需要在配置（MinioConfiguration）类上标注：
 *                      @EnableConfigurationProperties(MinioProperties.class)
 *                  或者
 *                      @ConfigurationPropertiesScan(配置参数类包名)
 *
 *          3、在配置参数类中，定义属性（endPoint、accessKey、secretKey、bucketName）
 *                         驼峰命名会自动映射到配置文件
 *
 *          4、在当前类中自动注入配置参数类对象（MinioProperties）
 *
 *
 *
 * @author: chen
 * @date: 2026/4/12 13:42
 */
@Configuration
@ConditionalOnProperty(name = "minio.endpoint")
@ConfigurationPropertiesScan(basePackages = "com.chen.lease.common.minio")
public class MinioConfiguration {


    @Autowired
    private MinioProperties minioProperties;


    @Bean
    public MinioClient minioClient(){
        MinioClient minioClient = MinioClient.builder()
                //minio服务器端点
                .endpoint(minioProperties.getEndpoint())
                //minio用户名和密码
                .credentials(minioProperties.getAccessKey(),minioProperties.getSecretKey())
                .build();

        return minioClient;
    }
}
