package com.chen.lease.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;


public enum ItemType implements BaseEnum {

    APARTMENT(1, "公寓"),

    ROOM(2, "房间");


    @EnumValue  //在接收到枚举对象后，实现从ItemType对象到code属性之间的相互映射，用于SQL的条件查询
    @JsonValue  //在查询到枚举对象后，实现从ItemType对象到code属性之间的相互映射，用于JSON的序列化（对象==》JSON串）和反序列化
    private Integer code;
    private String name;

    @Override
    public Integer getCode() {
        return this.code;
    }


    @Override
    public String getName() {
        return name;
    }

    ItemType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

}
