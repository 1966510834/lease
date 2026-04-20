package com.chen.lease.common.minio;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @description:Minio配置参数类
 *
 * @author: chen
 * @date: 2026/4/12 14:06
 */
@Data
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {


    private String endpoint;

    private String accessKey;

    private String secretKey;

    private String bucketName;
}
