package com.chen.lease.web.admin.mapper;

import com.chen.lease.model.entity.CityInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author liubo
* @description 针对表【city_info】的数据库操作Mapper
* @createDate 2023-07-24 15:48:00
* @Entity com.atguigu.lease.model.CityInfo
*/
public interface CityInfoMapper extends BaseMapper<CityInfo> {

    /**
     * 根据省份id获取城市信息列表
     * @param id 省份id
     * @return
     */
    List<CityInfo> getInfoByProvinceId(Long id);
}




