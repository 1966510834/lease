package com.chen.lease.web.app.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chen.lease.common.constant.RedisConstant;
import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.common.login.LoginUser;
import com.chen.lease.common.login.LoginUserHolder;
import com.chen.lease.common.result.ResultCodeEnum;
import com.chen.lease.common.utils.CodeUtils;
import com.chen.lease.common.utils.JwtUtil;
import com.chen.lease.model.entity.UserInfo;
import com.chen.lease.model.enums.BaseStatus;
import com.chen.lease.web.app.mapper.UserInfoMapper;
import com.chen.lease.web.app.service.LoginService;
import com.chen.lease.web.app.service.SmsService;
import com.chen.lease.web.app.vo.user.LoginVo;
import com.chen.lease.web.app.vo.user.UserInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private SmsService smsService;

    @Autowired
    private UserInfoMapper userInfoMapper;

    /**
     * 获取短信验证码
     * @param phone
     */
    @Override
    public void getSMSCode(String phone) {

        //1、通过CodeUtils工具类随机生成一个指定长度的验证码
        String code = CodeUtils.code(6);

        //2、生成一个key用于将验证码保存在redis中
            //key由指定前缀 + 手机号码组成
        String key = RedisConstant.APP_LOGIN_PREFIX + phone;

        //3、判断key是否已经存在
        if (redisTemplate.hasKey(key)){
            //若存在，获取当前key的剩余失效时间
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            //通过全部时间 - 当前剩余时间 判断是否小于60秒
            if(RedisConstant.APP_LOGIN_CODE_TTL_SEC - ttl < RedisConstant.ADMIN_LOGIN_CAPTCHA_TTL_SEC){
                //若小于60秒，则抛出异常，告诉用户验证码发送过于频繁
                throw new LeaseException(ResultCodeEnum.APP_SEND_SMS_TOO_OFTEN);
            }
        }

        //4、发送验证码
        smsService.sendCode(phone,code);

        //5、将发送的验证码以phone为key，code为value保存到redis中，并设置过期时间为5分钟
        redisTemplate.opsForValue().set(key,code,RedisConstant.APP_LOGIN_CODE_TTL_SEC, TimeUnit.SECONDS);

    }

    /**
     * App用户登录和注册方法
     * @param loginVo
     */
    @Override
    public String login(LoginVo loginVo) {
        //1、校验phone是否为空
        if(loginVo.getPhone()==null){
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_PHONE_EMPTY);
        }

        //2、校验验证码是否为空
        if(loginVo.getCode()==null){
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EMPTY);
        }

        //3、通过key(指定前缀和phone组成的)从redis中查询对应的验证码
        String key = RedisConstant.APP_LOGIN_PREFIX + loginVo.getPhone();
        String code = redisTemplate.opsForValue().get(key);
            //3.1 校验验证码是否过期
        if(code == null){
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EXPIRED);
        }
            //3、2 校验验证码是否错误
        if(!code.equals(loginVo.getCode())){
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }

        //4、通过phone从数据库中查询用户信息
        LambdaQueryWrapper<UserInfo> userInfoQueryWrapper = new LambdaQueryWrapper<>();
        userInfoQueryWrapper.eq(UserInfo::getPhone,loginVo.getPhone());
        UserInfo userInfo = userInfoMapper.selectOne(userInfoQueryWrapper);

            //4、1 判断用户是否存在
        if(userInfo == null){
                //用户不存在，则注册用户
            userInfo = new UserInfo();
            userInfo.setPhone(loginVo.getPhone());
            userInfo.setNickname("用户 - " + loginVo.getPhone().substring(7));
            userInfo.setStatus(BaseStatus.ENABLE);
            userInfoMapper.insert(userInfo);
        }
                //用户存在，则校验用户是否被封禁
        if(userInfo.getStatus() == BaseStatus.DISABLE){
            throw new LeaseException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }


        //5、创建token并返回
        return JwtUtil.createToken(userInfo.getId(),userInfo.getPhone());
    }

    /**
     * 获取登录用户信息
     * @return
     */
    @Override
    public UserInfoVo getUserInfo() {

        //1、从本地线程变量中拿到解析后的登录的用户id
        LoginUser loginUser = LoginUserHolder.getLoginUser();
        Long userId = loginUser.getUserId();

        //2、通过用户id从数据库中查询用户信息
        UserInfo userInfo = userInfoMapper.selectById(userId);

        //3、将用户信息封装到UserInfoVo中并返回
        UserInfoVo userInfoVo = new UserInfoVo(userInfo.getNickname(), userInfo.getAvatarUrl());

        return userInfoVo;
    }
}
