package com.chen.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Schema(description = "公寓&配套关系")
@TableName(value = "apartment_facility")
@Data
@NoArgsConstructor(access = AccessLevel.PUBLIC)      // 添加公共无参构造函数
@AllArgsConstructor(access = AccessLevel.PUBLIC)     // 添加公共全参构造函数
@Builder
public class ApartmentFacility extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公寓id")
    @TableField(value = "apartment_id")
    private Long apartmentId;

    @Schema(description = "设施id")
    @TableField(value = "facility_id")
    private Long facilityId;


}