package com.chen.lease.common.exception;

import com.chen.lease.common.result.ResultCodeEnum;
import lombok.Data;

/**
 * @description:当前项目的业务异常类
 * @author: chen
 * @date: 2026/4/14 12:39
 */
@Data
public class LeaseException extends RuntimeException{

    private Integer code;

    private String msg;


    public LeaseException(Integer code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }


    public LeaseException(ResultCodeEnum resultCodeEnum) {
        super(resultCodeEnum.getMessage());
        this.code = resultCodeEnum.getCode();
        this.msg = resultCodeEnum.getMessage();
    }


}
