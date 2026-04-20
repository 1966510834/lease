package com.chen.lease.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class BaseEntity implements Serializable {

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "创建时间")
    //fill属性：字段自动填充策略：INSERT：插入时填充、UPDATE：更新时填充
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    @JsonIgnore  // 在序列化时，这个字段不返回给前端
    private Date createTime;

    @Schema(description = "更新时间")
    @TableField(value = "update_time",fill = FieldFill.UPDATE)
    @JsonIgnore  // 在序列化时，这个字段不返回给前端
    private Date updateTime;

    @TableLogic  //处理逻辑删除  ==》加上后，myBatisPlus会自动帮我们处理逻辑删除的功能(只对通用方法有效)
    @Schema(description = "逻辑删除")
    @TableField("is_deleted")
    @JsonIgnore  // 在序列化时，这个字段不返回给前端
    private Byte isDeleted;

}