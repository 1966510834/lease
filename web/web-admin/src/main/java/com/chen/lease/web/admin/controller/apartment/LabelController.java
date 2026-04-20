package com.chen.lease.web.admin.controller.apartment;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chen.lease.common.result.Result;
import com.chen.lease.model.entity.LabelInfo;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.admin.service.LabelInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "标签管理")
@RestController
@RequestMapping("/admin/label")
public class LabelController {

    @Autowired
    private LabelInfoService labelInfoService;

    /**
     * （根据类型）查询标签列表
     * @param type 前端传入的类型参数。（实际前端传入的是一个String类型的1或者2）
     *        ⭐故：必须要在前端发送了请求后，
     *              将前端传入的String类型的type（实际是code）映射为code对应的ItemType枚举对象
     *             实现：
     *             方法一：
     *                1、编写自定义类型转换器：StringToItemTypeConverter 实现Converter<String, ItemType>接口
     *                2、在实现了WebMvcConfigurer接口的配置类中，注册自定义类型转换器：addFormatters(FormatterRegistry registry)
     *
     *      ⭐⭐⭐方法二：
     *                需求：我们有很多的枚举类都需要考虑类型转换的问题。按照方法一需要很多的Converter类。
     *                因此，我们可以使用ConverterFactory接口：
     *                      将同一个转换逻辑应用到一个接口的所有实现类
     *                1、因此我们可以定义一个`BaseEnum`接口，然后让所有的枚举类都实现该接口
     *                再自定义StringToBaseEnumConverter实现⭐ConverterFactory<String,BaseEnum>接口,
     *                   重写getConverter(Class<? extends T> targetType)方法，
     *                2、在实现了WebMvcConfigurer接口的配置类中，注册自定义类型转换器：addFormatters(FormatterRegistry registry)
     *
     *
     *
     *        ⭐相同的，在接收到ItemType类型的枚举对象后，进行相应处理之后，
     *             mybatis-plus在查询时，（SELECT * FROM label_info
     *                                   WHERE is_deleted=0 AND (type = ?)）
     *             所需要的查询条件是ItemType的code。
     *             所以又需要实现`code`属性到枚举对象实例的相互映射
     *             实现：
     *                1、在`ItemType`枚举类的`code`属性上增加一个注解`⭐@EnumValue`
     *                2、Mybatis-Plus可自动完成从ItemType对象到code属性之间的相互映射
     *
     *        ⭐在mybatis-plus从数据库中查询到数据之后
     *             默认返回给前端的是枚举对象的实例名称。如：ROOM
     *             因此，我们需要在枚举对象的实例上增加一个注解`⭐@JsonValue`
     *              这样，在mybatis-plus从数据库中查询到数据之后，
     *              完成从`ItemType`对象到`code`属性之间的互相映射
     *              将枚举对象的code属性返回给前端
     * @return
     */
    @Operation(summary = "（根据类型）查询标签列表")
    @GetMapping("list")
    public Result<List<LabelInfo>> labelList(@RequestParam(required = false) ItemType type) {

        LambdaQueryWrapper<LabelInfo> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(type != null, LabelInfo::getType, type);

        List<LabelInfo> list = labelInfoService.list(queryWrapper);


        return Result.ok(list);
    }

    @Operation(summary = "新增或修改标签信息")
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdateLabel(@RequestBody LabelInfo labelInfo) {

        labelInfoService.saveOrUpdate(labelInfo);

        return Result.ok();
    }

    @Operation(summary = "根据id删除标签信息")
    @DeleteMapping("deleteById")
    public Result deleteLabelById(@RequestParam Long id) {

        labelInfoService.removeById(id);

        return Result.ok();
    }
}
