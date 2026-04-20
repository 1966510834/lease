package com.chen.lease.common.exception;

import com.chen.lease.common.result.Result;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @description:全局异常处理类
 * @author: chen
 * @date: 2026/4/12 15:10
 */

@RestControllerAdvice
@Hidden
public class GlobalExceptionHandler {

    /**
     * 全局所有的Exception异常，都可以在这处理
     *
     *      异常处理优先级：本类精确 > 本类模糊 > 全局精确 > 全局模糊
     */
    @ExceptionHandler(Exception.class)
    public Result error(Exception e){
        e.printStackTrace();
        return Result.fail();
    }



    @ExceptionHandler(LeaseException.class)
    public Result error(LeaseException e){
        e.printStackTrace();
        return Result.fail(e.getCode(),e.getMsg());
    }

}
