package com.chen.lease.common.mybatisplus;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.Data;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @description: 用于配置mybatis-plus自动填充字段 填充的值
 * @author: chen
 * @date: 2026/4/11 17:06
 */
@Component
public class MybatisMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入时自动填充字段
     *
     * @param metaObject 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        //设置createTime字段的值自动填充为当前时间
        this.strictInsertFill(metaObject, "createTime", Date.class, new Date());
    }

    /**
     * 更新时自动填充字段
     *
     * @param metaObject 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        //设置updateTime字段的值自动填充为当前时间
        this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
    }
}
