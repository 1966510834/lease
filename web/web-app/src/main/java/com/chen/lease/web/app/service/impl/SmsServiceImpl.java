package com.chen.lease.web.app.service.impl;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.chen.lease.web.app.service.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SmsServiceImpl implements SmsService {

    @Autowired
    private Client client;

    /**
     * 发送短信验证码
     * @param phone
     * @param code
     */
    @Override
    public void sendCode(String phone, String code) {
        SendSmsVerifyCodeRequest sendSmsVerifyCodeRequest = new SendSmsVerifyCodeRequest();

        //设置手机号
        sendSmsVerifyCodeRequest.setPhoneNumber(phone);

        //设置签名
        sendSmsVerifyCodeRequest.setSignName("速通互联验证码");

        //设置模板id
        sendSmsVerifyCodeRequest.setTemplateCode("100001");

        //设置模板
        String templateParam = "{\"code\":\"" + code + "\",\"min\":\"5\"}";
        sendSmsVerifyCodeRequest.setTemplateParam(templateParam);

        //发送请求
        try {
            client.sendSmsVerifyCode(sendSmsVerifyCodeRequest);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }
}
