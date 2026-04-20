package com.chen.lease.common.utils;

import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.common.result.ResultCodeEnum;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * @description:Token工具类
 * @author: chen
 * @date: 2026/4/15 20:12
 */
public class JwtUtil {

    //token过期时间（单位：ms）
    private static long tokenExpiration = 60 * 60 * 1000L;
    //token签名
    private static SecretKey tokenSignKey = Keys.hmacShaKeyFor("M0PKKI6pYGVWWfDZw90a0lTpGYX1d4AQ".getBytes());

    /**
     * 用户登录时生成token的方法
     * @param userId
     * @param username
     * @return
     */
    public static String createToken(Long userId, String username) {
        String token = Jwts.builder().
                setSubject("USER_INFO").
                setExpiration(new Date(System.currentTimeMillis() + tokenExpiration)).

                //token中携带当前登录用户的userId和username
                claim("userId", userId).
                claim("username", username).

                //使用HS256算法进行签名，HS256：256指256位，即需要32个字母
                signWith(tokenSignKey, SignatureAlgorithm.HS256).
                compact();
        return token;
    }

    /**
     * 校验token的方法
     *      执行逻辑：只要没有抛出异常，则token是有效的
     * @param token
     * @return
     */
    public static Claims parseToken(String token){

        if (token==null){
            throw new LeaseException(ResultCodeEnum.ADMIN_LOGIN_AUTH);
        }

        try{
            JwtParser jwtParser = Jwts.parserBuilder().setSigningKey(tokenSignKey).build();

            //解析token，获取token中的Payload中的内容
            Claims claims = jwtParser.parseClaimsJws(token).getBody();
            //返回token中的Payload中的内容，用于后续的业务逻辑（如：登陆后通过token中的userid获取用户信息）
            return claims;
        }catch (ExpiredJwtException e){
            throw new LeaseException(ResultCodeEnum.TOKEN_EXPIRED);
        }catch (JwtException e){
            throw new LeaseException(ResultCodeEnum.TOKEN_INVALID);
        }
    }


    /**
     * 测试时，需要在这里生成一个长期有效的token，放在接口文档的全局参数配置中，才方便对接口进行测试
     * @param args
     */
    public static void main(String[] args) {
        System.out.println(createToken(8L, "17628247065"));
    }
}
