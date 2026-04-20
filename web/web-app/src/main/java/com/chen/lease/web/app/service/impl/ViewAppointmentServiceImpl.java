package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.chen.lease.model.entity.ApartmentInfo;
import com.chen.lease.model.entity.LabelInfo;
import com.chen.lease.model.entity.ViewAppointment;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.app.mapper.ApartmentInfoMapper;
import com.chen.lease.web.app.mapper.RoomInfoMapper;
import com.chen.lease.web.app.mapper.ViewAppointmentMapper;
import com.chen.lease.web.app.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.app.vo.apartment.ApartmentItemVo;
import com.chen.lease.web.app.vo.appointment.AppointmentDetailVo;
import com.chen.lease.web.app.vo.appointment.AppointmentItemVo;
import com.chen.lease.web.app.vo.graph.GraphVo;
import io.minio.messages.Item;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【view_appointment(预约看房信息表)】的数据库操作Service实现
 * @createDate 2023-07-26 11:12:39
 */
@Service
public class ViewAppointmentServiceImpl extends ServiceImpl<ViewAppointmentMapper, ViewAppointment>
        implements ViewAppointmentService {

    @Autowired
    private ApartmentInfoService apartmentInfoService;

    @Autowired
    private GraphInfoService graphInfoService;

    @Autowired
    private ApartmentLabelService apartmentLabelService;

    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;


    /**
     * 根据用户id查询预约看房列表
     * @param userId
     * @return
     */
    @Override
    public List<AppointmentItemVo> listItem(Long userId) {

        ArrayList<AppointmentItemVo> appointmentItemVos = new ArrayList<>();

        LambdaQueryWrapper<ViewAppointment> viewAppointmentQueryWrapper = new LambdaQueryWrapper<>();
        viewAppointmentQueryWrapper.eq(ViewAppointment::getUserId,userId);
        //拿到当前用户的预约看房列表
        List<ViewAppointment> viewAppointmentList = super.list(viewAppointmentQueryWrapper);

        if(CollectionUtils.isNotEmpty(viewAppointmentList)){
            for (ViewAppointment viewAppointment : viewAppointmentList) {
                AppointmentItemVo appointmentItemVo = new AppointmentItemVo();

                ApartmentInfo apartmentInfo = apartmentInfoService.getById(viewAppointment.getApartmentId());

                ArrayList<GraphVo> graphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.APARTMENT, apartmentInfo.getId());

                appointmentItemVo.setId(viewAppointment.getId());
                appointmentItemVo.setAppointmentTime(viewAppointment.getAppointmentTime());
                appointmentItemVo.setAppointmentStatus(viewAppointment.getAppointmentStatus());
                appointmentItemVo.setApartmentName(apartmentInfo.getName());
                appointmentItemVo.setGraphVoList(graphVos);

                appointmentItemVos.add(appointmentItemVo);
            }
        }

        return appointmentItemVos;
    }

    /**
     * 根据预约id查询预约看房详情信息
     * @param id
     * @return
     */
    @Override
    public AppointmentDetailVo getDetailById(Long id) {
        AppointmentDetailVo appointmentDetailVo = new AppointmentDetailVo();

        ViewAppointment viewAppointment = super.getById(id);

        ApartmentItemVo apartmentItemVo = new ApartmentItemVo();
        ApartmentInfo apartmentInfo = apartmentInfoService.getById(viewAppointment.getApartmentId());
        BeanUtils.copyProperties(apartmentInfo,apartmentItemVo);

        ArrayList<LabelInfo> labelInfos = apartmentLabelService.getLabelInfoListByApartmentId(apartmentInfo.getId());
        apartmentItemVo.setLabelInfoList(labelInfos);

        ArrayList<GraphVo> graphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.APARTMENT, apartmentInfo.getId());
        apartmentItemVo.setGraphVoList(graphVos);

        BigDecimal minRent = apartmentInfoMapper.getApartmentMinRent(apartmentInfo.getId());
        apartmentItemVo.setMinRent(minRent);

        BeanUtils.copyProperties(viewAppointment,appointmentDetailVo);
        appointmentDetailVo.setApartmentItemVo(apartmentItemVo);
        return appointmentDetailVo;
    }
}




