package com.chen.lease.web.admin.service;

import com.chen.lease.web.admin.vo.login.CaptchaVo;
import com.chen.lease.web.admin.vo.login.LoginVo;
import com.chen.lease.web.admin.vo.system.user.SystemUserInfoVo;

public interface LoginService {

    /**
     * 获取图形验证码
     * @return
     */
    CaptchaVo getCaptcha();

    /**
     * 登录
     * @param loginVo
     * @return
     */
    String login(LoginVo loginVo);

    /**
     * 根据userId获取用户个人信息
     * @param userId
     * @return
     */
    SystemUserInfoVo getSystemUserInfoVo(Long userId);
}
