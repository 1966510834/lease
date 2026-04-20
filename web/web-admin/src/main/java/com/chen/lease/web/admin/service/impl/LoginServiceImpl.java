package com.chen.lease.web.admin.service.impl;

import com.chen.lease.common.constant.RedisConstant;
import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.common.result.ResultCodeEnum;
import com.chen.lease.common.utils.JwtUtil;
import com.chen.lease.model.entity.SystemUser;
import com.chen.lease.model.enums.BaseStatus;
import com.chen.lease.web.admin.mapper.SystemUserMapper;
import com.chen.lease.web.admin.service.LoginService;
import com.chen.lease.web.admin.service.SystemUserService;
import com.chen.lease.web.admin.vo.login.CaptchaVo;
import com.chen.lease.web.admin.vo.login.LoginVo;
import com.chen.lease.web.admin.vo.system.user.SystemUserInfoVo;
import com.wf.captcha.SpecCaptcha;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private SystemUserMapper systemUserMapper;

    /**
     * 获取图形验证码
     * @return
     */
    @Override
    public CaptchaVo getCaptcha() {

        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 4);// 宽度、高度、位数


        //需要以key:value形式保存在redis中
            //code：验证码内容
        String code = specCaptcha.text().toLowerCase();
            //key：验证码key
        String key = RedisConstant.ADMIN_LOGIN_PREFIX + UUID.randomUUID();

        //保存到redis中：
        //      RedisConstant.ADMIN_LOGIN_CAPTCHA_TTL_SEC：失效时间
        //      TimeUnit.SECONDS：时间单位
        redisTemplate.opsForValue().set(key,code,RedisConstant.ADMIN_LOGIN_CAPTCHA_TTL_SEC, TimeUnit.SECONDS);


        //返回的图形验证码信息需要以toBase64(将图片转成一个String格式)的格式返回;再返回给前端redis中存储的图形验证码的key，用于校验
        return new CaptchaVo(specCaptcha.toBase64(),key);
    }

    /**
     * 登录
     * @param loginVo
     * @return
     */
    @Override
    public String login(LoginVo loginVo) {

        //判断验证码是否为空
        if(loginVo.getCaptchaCode() == null){
            //验证码为空
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EMPTY);
        }

        //判断验证码是否已过期
            //1、通过前端传入的验证码的key，从redis中获取验证码内容
        String code = redisTemplate.opsForValue().get(loginVo.getCaptchaKey());
            //2、判断从redis中获取的验证码是否为空
        if(code == null){
            //验证码已过期
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EXPIRED);
        }
            //toLowerCase()：将前端传入的验证码内容转成小写
        if(!code.equals(loginVo.getCaptchaCode().toLowerCase())){
            //验证码错误
            throw new LeaseException(ResultCodeEnum.ADMIN_CAPTCHA_CODE_ERROR);
        }

        //通过用户名查询用户信息
        SystemUser user =  systemUserMapper.getUserByName(loginVo.getUsername());

        //校验用户名和密码
            //1、判断用户是否存在
        if(user == null){
            //用户不存在
            throw new LeaseException(ResultCodeEnum.ADMIN_ACCOUNT_NOT_EXIST_ERROR);
        }
            //2、判断用户是否被禁用
        if(user.getStatus() == BaseStatus.DISABLE){
            //用户被禁用
            throw new LeaseException(ResultCodeEnum.ADMIN_ACCOUNT_DISABLED_ERROR);
        }
            //3、判断用户名和密码是否正确(需要将前端传来的用户密码进行md5加密后再进行比较)
        if(!user.getPassword().equals(DigestUtils.md5Hex(loginVo.getPassword()))){
            //用户名或密码错误
            throw new LeaseException(ResultCodeEnum.ADMIN_ACCOUNT_ERROR);
        }

        //返回Token
        return JwtUtil.createToken(user.getId(),user.getName());
    }

    @Override
    public SystemUserInfoVo getSystemUserInfoVo(Long userId) {

        SystemUser systemUser = systemUserMapper.selectById(userId);

        SystemUserInfoVo systemUserInfoVo = new SystemUserInfoVo();

        systemUserInfoVo.setName(systemUser.getName());
        systemUserInfoVo.setAvatarUrl(systemUser.getAvatarUrl());

        return systemUserInfoVo;
    }
}
