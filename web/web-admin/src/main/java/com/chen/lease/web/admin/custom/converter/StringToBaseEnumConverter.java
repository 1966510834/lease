package com.chen.lease.web.admin.custom.converter;

import com.chen.lease.model.enums.BaseEnum;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.stereotype.Component;

/**
 * ⭐⭐⭐⭐⭐
 * @description:所有枚举类的类型转换逻辑类
 *      实现ConverterFactory接口，用于实现枚举类的类型转换逻辑
 *      泛型参数：
 *          String：表示待转换的字符串类型
 *          BaseEnum：表示目标枚举类的父类
 *
 * 需要注册到Spring中：
 *      @Configuration
 *      public class WebMvcConfiguration implements WebMvcConfigurer {
 *          @Autowired
 *          private StringToBaseEnumConverter stringToBaseEnumConverter;
 *
 *          @Override
 *          public void addFormatters(FormatterRegistry registry) {
 *              registry.addConverterFactory(this.stringToBaseEnumConverter);
 *          }
 *      }
 * @author: chen
 * @date: 2026/4/11 20:20
 */
@Component
public class StringToBaseEnumConverter implements ConverterFactory<String, BaseEnum> {


    /**
     * 获取指定枚举类的类型转换器
     * @param targetType 目标枚举类的类型
     * @return 指定枚举类的类型转换器
     * @param <T> 目标枚举类的类型
     */
    @Override
    public <T extends BaseEnum> Converter<String, ? extends @Nullable T> getConverter(Class<T> targetType) {

        return new Converter<String, T>() {
            @Override
            public T convert(String source) {
                //获取当前枚举类的所有实例
                T[] enumConstants = targetType.getEnumConstants();

                //遍历所有实例
                for (T enumConstant : enumConstants) {
                    //用实例的code与传入的code进行比较，如果相等，则返回当前实例
                    if (enumConstant.getCode().equals(Integer.valueOf(source))) {
                        return enumConstant;
                    }
                }

                //找不到，则抛出异常
                throw new IllegalArgumentException("非法code: " + source);
            }
        };
    }
}
