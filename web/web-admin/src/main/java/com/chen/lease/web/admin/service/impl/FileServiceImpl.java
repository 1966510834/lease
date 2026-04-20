package com.chen.lease.web.admin.service.impl;

import com.chen.lease.common.minio.MinioProperties;
import com.chen.lease.web.admin.service.FileService;
import io.minio.*;
import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioProperties minioProperties;

    /**
     * 上传公寓或房间图片
     * @param file 前端上传的图片文件（MultipartFile：Spring框架提供的专用于接收上传文件的类）
     * @return 图片上传成功后，返回图片在minio服务器上的路径（URL）
     */
    @Override
    public String upload(MultipartFile file) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
            //判断桶是否存在
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .build());
            //若不存在桶
            if(!exists){
                //创建桶
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .build());

                //设置桶的权限：公共读
                minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .config(createBucketPolicyConfig(minioProperties.getBucketName()))
                        .build());
            }

            //上传后，桶中该文件的文件名（要求唯一）。“当前日期/UUID-文件名”
            String fileName = new SimpleDateFormat("yyyyMMdd").format(new Date())
                    + "/"
                    + UUID.randomUUID()
                    + "-"
                    + file.getOriginalFilename();

            //上传文件：putObject用于上传流文件
            minioClient.putObject(PutObjectArgs.builder()
                    //指定桶名
                    .bucket(minioProperties.getBucketName())
                    //设置上传的文件流、文件总大小、分块大小（填-1就行）
                    .stream(file.getInputStream(),file.getSize(),-1)
                    //指定上传后，桶中该文件的文件名（要求唯一）
                    .object(fileName)
                    //指定文件类型
                    .contentType(file.getContentType())
                    .build());

            //返回图片在minio服务器上的路径（URL）
        String URL = String.join("/",
                //端点
                minioProperties.getEndpoint(),
                //桶名
                minioProperties.getBucketName(),
                //文件名
                fileName);

        System.err.println("URL = " + URL);

        return URL;
    }


    /**
     * 创建桶的权限配置
     * @param bucketName 桶名
     * @return 权限字符串
     */
    private String createBucketPolicyConfig(String bucketName) {

        return """
            {
              "Statement" : [ {
                "Action" : "s3:GetObject",
                "Effect" : "Allow",
                "Principal" : "*",
                "Resource" : "arn:aws:s3:::%s/*"
              } ],
              "Version" : "2012-10-17"
            }
            """.formatted(bucketName);
    }
}
