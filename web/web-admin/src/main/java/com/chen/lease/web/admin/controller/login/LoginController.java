package com.chen.lease.web.admin.controller.login;


import com.chen.lease.common.login.LoginUser;
import com.chen.lease.common.login.LoginUserHolder;
import com.chen.lease.common.result.Result;
import com.chen.lease.web.admin.service.LoginService;
import com.chen.lease.web.admin.vo.login.CaptchaVo;
import com.chen.lease.web.admin.vo.login.LoginVo;
import com.chen.lease.web.admin.vo.system.user.SystemUserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "后台管理系统登录管理")
@RestController
@RequestMapping("/admin")
public class LoginController {

    @Autowired
    private LoginService service;

    @Operation(summary = "获取图形验证码")
    @GetMapping("login/captcha")
    public Result<CaptchaVo> getCaptcha() {

        CaptchaVo result = service.getCaptcha();

        return Result.ok(result);
    }

    @Operation(summary = "登录")
    @PostMapping("login")
    public Result<String> login(@RequestBody LoginVo loginVo) {

        String token  = service.login(loginVo);
        return Result.ok(token);
    }

    @Operation(summary = "获取登陆用户个人信息")
    @GetMapping("info")
    public Result<SystemUserInfoVo> info() {

        //从本地线程变量中获取登录userId
        Long userId = LoginUserHolder.getLoginUser().getUserId();

        SystemUserInfoVo result = service.getSystemUserInfoVo(userId);


        return Result.ok(result);
    }
}