package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.chen.lease.model.entity.*;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.model.enums.LeaseStatus;
import com.chen.lease.web.app.mapper.LeaseAgreementMapper;
import com.chen.lease.web.app.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.app.vo.agreement.AgreementDetailVo;
import com.chen.lease.web.app.vo.agreement.AgreementItemVo;
import com.chen.lease.web.app.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【lease_agreement(租约信息表)】的数据库操作Service实现
 * @createDate 2023-07-26 11:12:39
 */
@Service
public class LeaseAgreementServiceImpl extends ServiceImpl<LeaseAgreementMapper, LeaseAgreement>
        implements LeaseAgreementService {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private GraphInfoService graphInfoService;

    @Autowired
    private ApartmentInfoService apartmentInfoService;

    @Autowired
    private RoomInfoService roomInfoService;

    @Autowired
    private PaymentTypeService paymentTypeService;

    @Autowired
    private LeaseTermService leaseTermService;

    /**
     * 查询个人租约信息基本信息列表
     * @param phone 用户手机号
     * @return
     */
    @Override
    public List<AgreementItemVo> listItem(String phone) {
        ArrayList<AgreementItemVo> agreementItemVos = new ArrayList<>();

        LambdaQueryWrapper<LeaseAgreement> leaseAgreementQueryWrapper = new LambdaQueryWrapper<>();
        leaseAgreementQueryWrapper.eq(LeaseAgreement::getPhone,phone);
        List<LeaseAgreement> leaseAgreementList = super.list(leaseAgreementQueryWrapper);
        if(CollectionUtils.isNotEmpty(leaseAgreementList)){
            for (LeaseAgreement leaseAgreement : leaseAgreementList) {
                AgreementItemVo agreementItemVo = new AgreementItemVo();

                agreementItemVo.setId(leaseAgreement.getId());
                agreementItemVo.setLeaseStatus(leaseAgreement.getStatus());
                agreementItemVo.setLeaseStartDate(leaseAgreement.getLeaseStartDate());
                agreementItemVo.setLeaseEndDate(leaseAgreement.getLeaseEndDate());
                agreementItemVo.setSourceType(leaseAgreement.getSourceType());
                agreementItemVo.setRent(leaseAgreement.getRent());

                ArrayList<GraphVo> graphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.ROOM, leaseAgreement.getRoomId());
                agreementItemVo.setRoomGraphVoList(graphVos);

                ApartmentInfo apartmentInfo = apartmentInfoService.getById(leaseAgreement.getApartmentId());
                agreementItemVo.setApartmentName(apartmentInfo.getName());

                RoomInfo roomInfo = roomInfoService.getById(leaseAgreement.getRoomId());
                agreementItemVo.setRoomNumber(roomInfo.getRoomNumber());

                agreementItemVos.add(agreementItemVo);
            }
        }


        return agreementItemVos;
    }

    /**
     * 根据租约id获取租约详细信息
     * @param id 租约id
     * @return
     */
    @Override
    public AgreementDetailVo getDetailById(Long id) {

        AgreementDetailVo agreementDetailVo = new AgreementDetailVo();

        LeaseAgreement leaseAgreement = super.getById(id);
        BeanUtils.copyProperties(leaseAgreement,agreementDetailVo);

        ApartmentInfo apartmentInfo = apartmentInfoService.getById(leaseAgreement.getApartmentId());
        agreementDetailVo.setApartmentName(apartmentInfo.getName());

        ArrayList<GraphVo> apartmentGraphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.APARTMENT, leaseAgreement.getApartmentId());
        agreementDetailVo.setApartmentGraphVoList(apartmentGraphVos);

        RoomInfo roomInfo = roomInfoService.getById(leaseAgreement.getRoomId());
        agreementDetailVo.setRoomNumber(roomInfo.getRoomNumber());

        ArrayList<GraphVo> roomGraphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.ROOM, leaseAgreement.getRoomId());
        agreementDetailVo.setRoomGraphVoList(roomGraphVos);

        PaymentType paymentType = paymentTypeService.getById(leaseAgreement.getPaymentTypeId());
        agreementDetailVo.setPaymentTypeName(paymentType.getName());

        LeaseTerm leaseTerm = leaseTermService.getById(leaseAgreement.getLeaseTermId());
        agreementDetailVo.setLeaseTermMonthCount(leaseTerm.getMonthCount());
        agreementDetailVo.setLeaseTermUnit(leaseTerm.getUnit());



        return agreementDetailVo;
    }


    /**
     * 根据id更新租约状态
     * @param id 租约id
     * @param leaseStatus 租约新状态
     */
    @Override
    public void updateStatusById(Long id, LeaseStatus leaseStatus) {
        LeaseAgreement leaseAgreement = super.getById(id);

        leaseAgreement.setStatus(leaseStatus);
    }
}




