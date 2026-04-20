package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.model.entity.PaymentType;
import com.chen.lease.model.entity.RoomPaymentType;
import com.chen.lease.web.app.mapper.PaymentTypeMapper;
import com.chen.lease.web.app.service.LeaseTermService;
import com.chen.lease.web.app.service.PaymentTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.app.service.RoomPaymentTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author liubo
* @description 针对表【payment_type(支付方式表)】的数据库操作Service实现
* @createDate 2023-07-26 11:12:39
*/
@Service
public class PaymentTypeServiceImpl extends ServiceImpl<PaymentTypeMapper, PaymentType>
    implements PaymentTypeService{

    @Autowired
    private RoomPaymentTypeService roomPaymentTypeService;

    /**
     * 根据房间id获取可选支付方式列表
     * @param id
     * @return
     */
    @Override
    public List<PaymentType> listByRoomId(Long id) {

        LambdaQueryWrapper<RoomPaymentType> roomPaymentTypeQueryWrapper = new LambdaQueryWrapper<>();
        roomPaymentTypeQueryWrapper.eq(RoomPaymentType::getRoomId,id);
        List<RoomPaymentType> roomPaymentTypeList = roomPaymentTypeService.list(roomPaymentTypeQueryWrapper);

        ArrayList<PaymentType> paymentTypes = new ArrayList<>();

        for (RoomPaymentType roomPaymentType : roomPaymentTypeList) {
            Long paymentTypeId = roomPaymentType.getPaymentTypeId();

            PaymentType paymentType = super.getById(paymentTypeId);

            paymentTypes.add(paymentType);
        }

        return paymentTypes;
    }
}




