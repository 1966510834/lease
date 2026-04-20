package com.chen.lease.common.utils;

import org.apache.commons.lang3.RandomUtils;

/**
 * @description:随机生成一个指定位数的验证码的工具类
 * @author: chen
 * @date: 2026/4/16 14:29
 */
public class CodeUtils {

    public static String code(int length){
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(RandomUtils.nextInt(0, 10));
        }
        return code.toString();
    }
}
