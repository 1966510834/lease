package com.chen.lease.web.admin.custom.converter;

import com.chen.lease.model.enums.ItemType;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * @description:将String类型转换为ItemType类型的Converter类
 *
 * ⭐需要在实现了WebMvcConfig接口的配置类中配置该Converter类
 *
 * 【已弃用】
 *
 * @author: chen
 * @date: 2026/4/11 19:16
 */
@Component
public class StringToItemConverter implements Converter<String, ItemType> {

    @Override
    public ItemType convert(String code) {

        // 获取所有ItemType枚举类的所有实例
        ItemType[] values = ItemType.values();

        //遍历所有实例
        for (ItemType itemType : values) {
            //用实例的code与传入的code进行比较，如果相等，则返回当前实例
            if (itemType.getCode().equals(Integer.valueOf(code))) {
                return itemType;
            }
        }

        //找不到，则抛出异常
        throw new IllegalArgumentException("无效的ItemType code: " + code);
    }
}
