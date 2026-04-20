package com.chen.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.common.result.ResultCodeEnum;
import com.chen.lease.model.entity.*;
import com.chen.lease.web.admin.mapper.LeaseAgreementMapper;
import com.chen.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.admin.vo.agreement.AgreementQueryVo;
import com.chen.lease.web.admin.vo.agreement.AgreementVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liubo
 * @description 针对表【lease_agreement(租约信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class LeaseAgreementServiceImpl extends ServiceImpl<LeaseAgreementMapper, LeaseAgreement>
        implements LeaseAgreementService {

    @Autowired
    private LeaseAgreementMapper leaseAgreementMapper;

    @Autowired
    private ApartmentInfoService apartmentInfoService;

    @Autowired
    private RoomInfoService roomInfoService;

    @Autowired
    private PaymentTypeService paymentTypeService;

    @Autowired
    private LeaseTermService leaseTermService;

    /**
     * 根据条件分页查询租约信息
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return
     */
    @Override
    public IPage<AgreementVo> pageAgreement(IPage<AgreementVo> page, AgreementQueryVo queryVo) {
        return leaseAgreementMapper.pageAgreement(page,queryVo);
    }

    /**
     * 根据id查询租约信息
     * @param id 租约id
     * @return AgreementVo
     */
    @Override
    public AgreementVo getLeaseAgreementVoById(Long id) {

        //1、查询租约基本信息
        LeaseAgreement leaseAgreement = super.getById(id);

        if (leaseAgreement == null){
            throw new LeaseException(ResultCodeEnum.LEASE_AGREEMENT_NOT_FOUND);
        }

        //2、查询租约公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoService.getById(leaseAgreement.getApartmentId());

        //3、查询租约房间信息
        RoomInfo roomInfo = roomInfoService.getById(leaseAgreement.getRoomId());

        //4、查询租约支付方式
        PaymentType paymentType = paymentTypeService.getById(leaseAgreement.getPaymentTypeId());

        //5、查询租约租期信息
        LeaseTerm leaseTerm = leaseTermService.getById(leaseAgreement.getLeaseTermId());

        //6、组合
        AgreementVo agreementVo = new AgreementVo();
        agreementVo.setApartmentInfo(apartmentInfo);
        agreementVo.setRoomInfo(roomInfo);
        agreementVo.setPaymentType(paymentType);
        agreementVo.setLeaseTerm(leaseTerm);
        BeanUtils.copyProperties(leaseAgreement,agreementVo);

        return agreementVo;
    }
}




