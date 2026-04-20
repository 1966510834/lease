package com.chen.lease.web.admin.controller.apartment;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chen.lease.common.result.Result;
import com.chen.lease.model.entity.AttrKey;
import com.chen.lease.model.entity.AttrValue;
import com.chen.lease.web.admin.service.AttrKeyService;
import com.chen.lease.web.admin.service.AttrValueService;
import com.chen.lease.web.admin.vo.attr.AttrKeyVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


@Tag(name = "房间属性管理")
@RestController
@RequestMapping("/admin/attr")
public class AttrController {

    @Autowired
    private AttrKeyService attrKeyService;

    @Autowired
    private AttrValueService attrValueService;

    @Operation(summary = "新增或更新属性名称")
    @PostMapping("key/saveOrUpdate")
    public Result saveOrUpdateAttrKey(@RequestBody AttrKey attrKey) {
        attrKeyService.saveOrUpdate(attrKey);
        return Result.ok();
    }

    @Operation(summary = "新增或更新属性值")
    @PostMapping("value/saveOrUpdate")
    public Result saveOrUpdateAttrValue(@RequestBody AttrValue attrValue) {
        attrValueService.saveOrUpdate(attrValue);
        return Result.ok();
    }


    @Operation(summary = "查询全部属性名称和属性值列表")
    @GetMapping("list")
    public Result<List<AttrKeyVo>> listAttrInfo() {

        //⭐⭐⭐:方法一
//
//        //返回的所有属性名称和其对应的属性值列表
//        List<AttrKeyVo> attrKeyVoList = new ArrayList<>();
//
//        //查询出所有属性名称列表
//        List<AttrKey> list = attrKeyService.list();
//
//        //遍历基本属性名称列表
//        for (AttrKey attrKey : list) {
//            AttrKeyVo attrKeyVo = new AttrKeyVo();
//            //将attrKey复制给attrKeyVo
//            BeanUtils.copyProperties(attrKey, attrKeyVo);
//
//            //获取属性名称的id
//            Long attrKeyId = attrKey.getId();
//
//            //设置条件构造器
//            LambdaQueryWrapper<AttrValue> queryWrapper = new LambdaQueryWrapper<>();
//
//            //设置条件：属性值的属性名称id == 属性名称的id
//            queryWrapper.eq(AttrValue::getAttrKeyId, attrKeyId);
//
//            //获取该属性名称对应的属性值列表
//            List<AttrValue> attrValueList = attrValueService.list(queryWrapper);
//
//            //将属性值列表设置到属性名称的vo对象中
//            attrKeyVo.setAttrValueList(attrValueList);
//
//            //将属性名称对象添加到返回列表中
//            attrKeyVoList.add(attrKeyVo);
//        }
//
//
//        return Result.ok(attrKeyVoList);


        //⭐⭐⭐:方法二
        List<AttrKeyVo> list = attrKeyService.listAttrInfo();

        return Result.ok(list);
    }

    @Operation(summary = "根据id删除属性名称")
    @DeleteMapping("key/deleteById")
    public Result removeAttrKeyById(@RequestParam Long attrKeyId) {
        attrKeyService.removeById(attrKeyId);
        /**
         * 删除属性名称后，该属性名称对应的属性值也需要删除
         */
        //设置条件构造器
        LambdaQueryWrapper<AttrValue> queryWrapper = new LambdaQueryWrapper<>();

        //设置条件：属性值的属性名称id == 属性名称的id
        queryWrapper.eq(AttrValue::getAttrKeyId, attrKeyId);

        attrValueService.remove(queryWrapper);
        return Result.ok();
    }

    @Operation(summary = "根据id删除属性值")
    @DeleteMapping("value/deleteById")
    public Result removeAttrValueById(@RequestParam Long id) {
        attrValueService.removeById(id);
        return Result.ok();
    }

}
