package com.chen.lease.web.admin.custom.interceptor;

import com.chen.lease.common.login.LoginUser;
import com.chen.lease.common.login.LoginUserHolder;
import com.chen.lease.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * @description: 校验token的拦截器
 *          需要在WebMvcConfiguration类中配置拦截器对哪些请求进行拦截
 * @author: chen
 * @date: 2026/4/15 21:45
 */
@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //从请求头中拿到token
            //access-token是前后端约定的token的名称
        String token = request.getHeader("access-token");

        //校验token：只要parseToken方法没有抛出异常，则token是有效的
        Claims claims = JwtUtil.parseToken(token);

            //校验后，将token中的userId保存到本地线程变量中
        Long userId = claims.get("userId", Long.class);
        String username = claims.get("username", String.class);
        LoginUserHolder.setLoginUser(new LoginUser(userId,username));


        //token校验通过，放行
        return true;
    }


    /**
     * 在请求处理完成后，执行该方法
     * @param request
     * @param response
     * @param handler
     * @param ex
     * @throws Exception
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {

        //请求处理结束之后，在本地线程变量中移除保存的LoginUser对象
        LoginUserHolder.clear();
    }
}
