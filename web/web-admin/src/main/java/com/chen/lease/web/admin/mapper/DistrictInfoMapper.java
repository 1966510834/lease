package com.chen.lease.web.admin.mapper;

import com.chen.lease.model.entity.DistrictInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author liubo
* @description 针对表【district_info】的数据库操作Mapper
* @createDate 2023-07-24 15:48:00
* @Entity com.atguigu.lease.model.DistrictInfo
*/
public interface DistrictInfoMapper extends BaseMapper<DistrictInfo> {

    /**
     * 根据城市id获取区县信息列表
     * @param id
     * @return
     */
    List<DistrictInfo> getInfoByCityId(Long id);
}




