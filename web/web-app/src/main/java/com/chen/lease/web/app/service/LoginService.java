package com.chen.lease.web.app.service;

import com.chen.lease.web.app.vo.user.LoginVo;
import com.chen.lease.web.app.vo.user.UserInfoVo;

public interface LoginService {

    /**
     * 获取短信验证码
     * @param phone
     */
    void getSMSCode(String phone);

    /**
     * App用户登录的注册
     * @param loginVo
     */
    String login(LoginVo loginVo);

    /**
     * 获取登录用户信息
     * @return
     */
    UserInfoVo getUserInfo();
}
