package com.chen.lease.web.app.service;

import com.chen.lease.model.entity.ApartmentLabel;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chen.lease.model.entity.LabelInfo;

import java.util.ArrayList;

/**
* @author liubo
* @description 针对表【apartment_label(公寓标签关联表)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface ApartmentLabelService extends IService<ApartmentLabel> {

    /**
     * 根据公寓id查询标签列表
     * @param apartmentId
     * @return
     */
    ArrayList<LabelInfo> getLabelInfoListByApartmentId(Long apartmentId);
}
