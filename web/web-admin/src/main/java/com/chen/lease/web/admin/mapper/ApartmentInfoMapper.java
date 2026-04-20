package com.chen.lease.web.admin.mapper;

import com.chen.lease.model.entity.ApartmentInfo;
import com.chen.lease.model.enums.LeaseStatus;
import com.chen.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
* @author liubo
* @description 针对表【apartment_info(公寓信息表)】的数据库操作Mapper
* @createDate 2023-07-24 15:48:00
* @Entity com.atguigu.lease.model.ApartmentInfo
*/
public interface ApartmentInfoMapper extends BaseMapper<ApartmentInfo> {

    /**
     * 根据条件分页查询公寓列表
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return IPage<ApartmentItemVo>
     */
    IPage<ApartmentItemVo> pageItem(Page<ApartmentItemVo> page, ApartmentQueryVo queryVo);

}




