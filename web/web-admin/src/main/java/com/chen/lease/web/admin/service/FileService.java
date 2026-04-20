package com.chen.lease.web.admin.service;

import io.minio.errors.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public interface FileService {

    /**
     * 上传公寓或房间图片
     * @param file 前端上传的图片文件（MultipartFile：Spring框架提供的专用于接收上传文件的类）
     * @return 图片上传成功后，返回图片在minio服务器上的路径（URL）
     */
    String upload(MultipartFile file) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException;
}
