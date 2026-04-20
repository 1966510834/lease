package com.chen.lease.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@Schema(description = "房间&标签关联表")
@TableName(value = "room_label")
@Data
@NoArgsConstructor(access = AccessLevel.PUBLIC)      // 添加公共无参构造函数
@AllArgsConstructor(access = AccessLevel.PUBLIC)     // 添加公共全参构造函数
@Builder
public class RoomLabel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "房间id")
    @TableField(value = "room_id")
    private Long roomId;

    @Schema(description = "标签id")
    @TableField(value = "label_id")
    private Long labelId;

}