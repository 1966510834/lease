package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.model.entity.ApartmentLabel;
import com.chen.lease.model.entity.LabelInfo;
import com.chen.lease.web.app.service.ApartmentLabelService;
import com.chen.lease.web.app.mapper.ApartmentLabelMapper;
import com.chen.lease.web.app.service.LabelInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author liubo
* @description 针对表【apartment_label(公寓标签关联表)】的数据库操作Service实现
* @createDate 2023-07-26 11:12:39
*/
@Service
public class ApartmentLabelServiceImpl extends ServiceImpl<ApartmentLabelMapper, ApartmentLabel>
    implements ApartmentLabelService{

    @Autowired
    private LabelInfoService labelInfoService;

    /**
     * 根据公寓id获取标签信息
     * @param apartmentId
     * @return
     */
    @Override
    public ArrayList<LabelInfo> getLabelInfoListByApartmentId(Long apartmentId) {
        ArrayList<LabelInfo> labelInfos = new ArrayList<>();

        LambdaQueryWrapper<ApartmentLabel> apartmentLabelLambdaQueryWrapper = new LambdaQueryWrapper<>();
        apartmentLabelLambdaQueryWrapper.eq(ApartmentLabel::getApartmentId,apartmentId);
        List<ApartmentLabel> apartmentLabelList = super.list(apartmentLabelLambdaQueryWrapper);

        if(CollectionUtils.isNotEmpty(apartmentLabelList)){
            for (ApartmentLabel apartmentLabel : apartmentLabelList) {
                LabelInfo labelInfo = labelInfoService.getById(apartmentLabel.getLabelId());
                labelInfos.add(labelInfo);
            }
        }
        return labelInfos;
    }
}
