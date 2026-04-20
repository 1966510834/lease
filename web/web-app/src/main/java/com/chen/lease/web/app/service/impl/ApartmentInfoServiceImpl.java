package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.chen.lease.model.entity.*;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.app.mapper.ApartmentInfoMapper;
import com.chen.lease.web.app.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.app.vo.apartment.ApartmentDetailVo;
import com.chen.lease.web.app.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【apartment_info(公寓信息表)】的数据库操作Service实现
 * @createDate 2023-07-26 11:12:39
 */
@Service
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo>
        implements ApartmentInfoService {


    @Autowired
    private GraphInfoService graphInfoService;

    @Autowired
    private ApartmentLabelService apartmentLabelService;

    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;

    @Autowired
    private ApartmentFacilityService apartmentFacilityService;

    @Autowired
    private FacilityInfoService facilityInfoService;

    /**
     * 根据id获取公寓的详细信息
     * @param id
     * @return
     */
    @Override
    public ApartmentDetailVo getDetailById(Long id) {

        ApartmentDetailVo apartmentDetailVo = new ApartmentDetailVo();

        //查询公寓基本信息
        ApartmentInfo apartmentInfo = super.getById(id);

        //查询公寓图片列表
        ArrayList<GraphVo> graphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.APARTMENT, id);

        //查询公寓标签列表
        ArrayList<LabelInfo> labelInfos = apartmentLabelService.getLabelInfoListByApartmentId(id);

        //查询公寓配套列表
        ArrayList<FacilityInfo> facilityInfos = new ArrayList<>();

        LambdaQueryWrapper<ApartmentFacility> apartmentFacilityQueryWrapper = new LambdaQueryWrapper<>();
        apartmentFacilityQueryWrapper.eq(ApartmentFacility::getApartmentId,id);
        List<ApartmentFacility> apartmentFacilityList = apartmentFacilityService.list(apartmentFacilityQueryWrapper);

        if(!CollectionUtils.isEmpty(apartmentFacilityList)){
            for (ApartmentFacility apartmentFacility : apartmentFacilityList) {
                FacilityInfo facilityInfo = facilityInfoService.getById(apartmentFacility.getFacilityId());
                facilityInfos.add(facilityInfo);
            }
        }

        //查询公寓最小租金
        BigDecimal minRent = apartmentInfoMapper.getApartmentMinRent(id);


        BeanUtils.copyProperties(apartmentInfo,apartmentDetailVo);
        apartmentDetailVo.setGraphVoList(graphVos);
        apartmentDetailVo.setLabelInfoList(labelInfos);
        apartmentDetailVo.setFacilityInfoList(facilityInfos);
        apartmentDetailVo.setMinRent(minRent);

        return apartmentDetailVo;
    }
}




