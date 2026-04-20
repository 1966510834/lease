package com.chen.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.model.entity.DistrictInfo;
import com.chen.lease.web.admin.service.DistrictInfoService;
import com.chen.lease.web.admin.mapper.DistrictInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author liubo
* @description 针对表【district_info】的数据库操作Service实现
* @createDate 2023-07-24 15:48:00
*/
@Service
public class DistrictInfoServiceImpl extends ServiceImpl<DistrictInfoMapper, DistrictInfo>
    implements DistrictInfoService{

    @Autowired
    private DistrictInfoMapper districtInfoMapper;

    /**
     * 根据城市id获取区县信息列表
     * @param id
     * @return
     */
    @Override
    public List<DistrictInfo> getInfoByCityId(Long id) {
        return districtInfoMapper.getInfoByCityId(id);
    }
}




