package com.chen.lease.web.admin.controller.apartment;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chen.lease.common.result.Result;
import com.chen.lease.model.entity.PaymentType;
import com.chen.lease.web.admin.service.PaymentTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "支付方式管理")
@RequestMapping("/admin/payment")
@RestController
public class PaymentTypeController {


    @Autowired
    private PaymentTypeService paymentTypeService;

    @Operation(summary = "查询全部支付方式列表")
    @GetMapping("list")
    public Result<List<PaymentType>> listPaymentType() {

        /**
         * 解决逻辑删除的问题：
         *      查询时只需要查询is_deleted = 0的数据即可
         *      解决方案：
         *          1、在查询时，手动设置条件构造器：LambdaQueryWrapper<T>;再设置具体的条件
         *
         *              //设置条件构造器（Lambda版本）
         *              LambdaQueryWrapper<PaymentType> queryWrapper = new LambdaQueryWrapper<>();
         *              //设置具体条件：is_deleted = 0才会被查询 ==》 表示没有被删除的支付方式
         *              queryWrapper.eq(PaymentType::getIsDeleted,0);
         *
         *          2、在实体类的is_deleted字段上，使用@TableLogic注解
         *                      让mybatis-plus自动帮我们处理逻辑删除的功能
         *                      (注意：@TableLogic注解只对通过mybatis-plus操作数据库的操作有效，
         *                           自定义的sql语句，需要自己手动处理逻辑删除的功能
         *                      )
         */
        List<PaymentType> list = paymentTypeService.list();
        return Result.ok(list);
    }

    @Operation(summary = "保存或更新支付方式")
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdatePaymentType(@RequestBody PaymentType paymentType) {

        /**
         * 保存或更新支付方式：
         *      saveOrUpdate()方法会根据id是否为空来判断是新增还是更新
         *          如果id为空，则新增
         *          如果id不为空，则更新
         *      故：需要与前端商定好，前端传递id，则更新，不传递id，则新增
         */
        paymentTypeService.saveOrUpdate(paymentType);

        return Result.ok();
    }

    @Operation(summary = "根据ID删除支付方式")
    @DeleteMapping("deleteById")
    public Result deletePaymentById(@RequestParam Long id) {


        /**
         * 删除支付方式：
         *      因为在实体中给isDeleted字段添加了@TableLogic注解，
         *      所以在删除时，会自动将isDeleted字段设置为1，表示逻辑删除
         *
         *      调用removeById()方法后的sql语句实际是：
         *          UPDATE payment_type SET update_time=?, is_deleted=1 WHERE id=? AND is_deleted=0
         */
        paymentTypeService.removeById(id);
        return Result.ok();
    }

}















