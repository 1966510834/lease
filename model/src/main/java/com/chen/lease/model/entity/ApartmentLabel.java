package com.chen.lease.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@Schema(description = "公寓标签关联表")
@TableName(value = "apartment_label")
@Data
@NoArgsConstructor(access = AccessLevel.PUBLIC)      // 添加公共无参构造函数
@AllArgsConstructor(access = AccessLevel.PUBLIC)     // 添加公共全参构造函数
@Builder
public class ApartmentLabel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公寓id")
    @TableField(value = "apartment_id")
    private Long apartmentId;

    @Schema(description = "标签id")
    @TableField(value = "label_id")
    private Long labelId;

}