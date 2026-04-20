package com.chen.lease.common.login;

/**
 * @description: 构建本地线程变量，用于保存登录用户信息
 *          在登录成功后，将token中的用户信息保存到本地线程变量中，在后续的请求中，可以直接从本地线程变量中获取用户信息
 * @author: chen
 * @date: 2026/4/15 22:26
 */
public class LoginUserHolder {

    /**
     * 构建本地线程变量
     */
    public static ThreadLocal<LoginUser> threadLocal = new ThreadLocal<>();

    /**
     * 设置本地线程变量中保存的内容
     * @param loginUser
     */
    public static void setLoginUser(LoginUser loginUser) {
        threadLocal.set(loginUser);
    }

    /**
     * 获取本地线程变量中保存的内容
     * @return
     */
    public static LoginUser getLoginUser() {
        return threadLocal.get();
    }

    /**
     * 清除本地线程变量中保存的内容
     */
    public static void clear() {
        threadLocal.remove();
    }
}
