package com.chen.lease.common.login;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @description:本地线程变量中保存的对象类型
 * @author: chen
 * @date: 2026/4/15 22:28
 */
@Data
@AllArgsConstructor
public class LoginUser {

    private Long userId;
    private String username;
}
