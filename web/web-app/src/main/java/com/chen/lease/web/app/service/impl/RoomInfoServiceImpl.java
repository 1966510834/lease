package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.common.login.LoginUserHolder;
import com.chen.lease.common.result.ResultCodeEnum;
import com.chen.lease.model.entity.*;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.app.mapper.ApartmentInfoMapper;
import com.chen.lease.web.app.mapper.RoomInfoMapper;
import com.chen.lease.web.app.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.app.vo.apartment.ApartmentItemVo;
import com.chen.lease.web.app.vo.attr.AttrValueVo;
import com.chen.lease.web.app.vo.fee.FeeValueVo;
import com.chen.lease.web.app.vo.graph.GraphVo;
import com.chen.lease.web.app.vo.room.RoomDetailVo;
import com.chen.lease.web.app.vo.room.RoomItemVo;
import com.chen.lease.web.app.vo.room.RoomQueryVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【room_info(房间信息表)】的数据库操作Service实现
 * @createDate 2023-07-26 11:12:39
 */
@Service
@Slf4j
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo>
        implements RoomInfoService {

    @Autowired
    private RoomInfoMapper roomInfoMapper;

    @Autowired
    private GraphInfoService graphInfoService;

    @Autowired
    private RoomAttrValueService roomAttrValueService;

    @Autowired
    private AttrValueService attrValueService;

    @Autowired
    private AttrKeyService attrKeyService;

    @Autowired
    private RoomFacilityService roomFacilityService;

    @Autowired
    private FacilityInfoService facilityInfoService;

    @Autowired
    private RoomLabelService roomLabelService;


    @Autowired
    private RoomPaymentTypeService roomPaymentTypeService;

    @Autowired
    private PaymentTypeService paymentTypeService;

    @Autowired
    private ApartmentFeeValueService apartmentFeeValueService;

    @Autowired
    private FeeValueService feeValueService;

    @Autowired
    private FeeKeyService feeKeyService;

    @Autowired
    private RoomLeaseTermService roomLeaseTermService;

    @Autowired
    private LeaseTermService leaseTermService;

    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;


    @Autowired
    private BrowsingHistoryService browsingHistoryService;

    /**
     * 根据条件分页查询房间列表
     * @param page
     * @param queryVo
     * @return
     */
    @Override
    public IPage<RoomItemVo> pageRoomInfo(Page<RoomItemVo> page, RoomQueryVo queryVo) {
        return roomInfoMapper.pageRoomInfo(page,queryVo);
    }

    /**
     * 根据id获取房间的详细信息
     * @param id
     * @return
     */
    @Override
    public RoomDetailVo getDetailById(Long id) {

        RoomDetailVo roomDetailVo = new RoomDetailVo();

        //查询房间基本信息
        RoomInfo roomInfo = super.getById(id);
        if (roomInfo == null){
            throw new LeaseException(ResultCodeEnum.LEASE_AGREEMENT_ROOM_NOT_FOUND);
        }

        //查询所属公寓信息
        ApartmentItemVo apartmentItemVo = apartmentInfoMapper.getApartmentByRoomId(id);
            //查询公寓的最低租金
        apartmentItemVo.setMinRent(apartmentInfoMapper.getApartmentMinRent(apartmentItemVo.getId()));

        //查询房间图片列表
        ArrayList<GraphVo> graphVos = graphInfoService.getGraphVoListByItemTypeAndItemId(ItemType.ROOM, id);

        //查询房间属性信息列表
        LambdaQueryWrapper<RoomAttrValue> roomAttrValueQueryWrapper = new LambdaQueryWrapper<>();
        roomAttrValueQueryWrapper.eq(RoomAttrValue::getRoomId,id);
        List<RoomAttrValue> roomAttrValueList = roomAttrValueService.list(roomAttrValueQueryWrapper);
        ArrayList<AttrValueVo> attrValueVos = new ArrayList<>();
        if(!CollectionUtils.isEmpty(roomAttrValueList)){
            for (RoomAttrValue roomAttrValue : roomAttrValueList) {
                AttrValue attrValue = attrValueService.getById(roomAttrValue.getAttrValueId());

                AttrKey attrKey = attrKeyService.getById(attrValue.getAttrKeyId());

                AttrValueVo attrValueVo = new AttrValueVo();
                attrValueVo.setId(attrValue.getId());
                attrValueVo.setName(attrValue.getName());
                attrValueVo.setAttrKeyId(attrValue.getAttrKeyId());
                attrValueVo.setAttrKeyName(attrKey.getName());

                attrValueVos.add(attrValueVo);
            }
        }

        //查询房间配套信息列表
        LambdaQueryWrapper<RoomFacility> roomFacilityQueryWrapper = new LambdaQueryWrapper<>();
        roomFacilityQueryWrapper.eq(RoomFacility::getRoomId,id);
        List<RoomFacility> roomFacilityList = roomFacilityService.list(roomFacilityQueryWrapper);
        ArrayList<FacilityInfo> facilityInfos = new ArrayList<>();
        if(!CollectionUtils.isEmpty(roomFacilityList)){
            for (RoomFacility roomFacility : roomFacilityList) {
                FacilityInfo facilityInfo = facilityInfoService.getById(roomFacility.getFacilityId());
                facilityInfos.add(facilityInfo);
            }
        }


        //查询房间标签信息列表
        ArrayList<LabelInfo> labelInfos = roomLabelService.getLabelInfoListByRoomId(id);


        //查询房间支付方式列表
        LambdaQueryWrapper<RoomPaymentType> roomPaymentTypeQueryWrapper = new LambdaQueryWrapper<>();
        roomPaymentTypeQueryWrapper.eq(RoomPaymentType::getRoomId,id);
        List<RoomPaymentType> roomPaymentTypeList = roomPaymentTypeService.list(roomPaymentTypeQueryWrapper);
        ArrayList<PaymentType> paymentInfos = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(roomPaymentTypeList)){
            for (RoomPaymentType roomPayment : roomPaymentTypeList) {
                PaymentType paymentInfo = paymentTypeService.getById(roomPayment.getPaymentTypeId());
                paymentInfos.add(paymentInfo);
            }
        }

        //查询房间杂费列表
        Long apartmentId = roomInfo.getApartmentId();
        LambdaQueryWrapper<ApartmentFeeValue> apartmentFeeValueQueryWrapper = new LambdaQueryWrapper<>();
        apartmentFeeValueQueryWrapper.eq(ApartmentFeeValue::getApartmentId,apartmentId);
        List<ApartmentFeeValue> apartmentFeeValueList = apartmentFeeValueService.list(apartmentFeeValueQueryWrapper);
        ArrayList<FeeValueVo> feeValueVos = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(apartmentFeeValueList)){
            for (ApartmentFeeValue apartmentFeeValue : apartmentFeeValueList) {
                FeeValueVo feeValueVo = new FeeValueVo();
                FeeValue feeValue = feeValueService.getById(apartmentFeeValue.getFeeValueId());
                FeeKey feeKey = feeKeyService.getById(feeValue.getFeeKeyId());
                BeanUtils.copyProperties(feeValue,feeValueVo);
                feeValueVo.setFeeKeyName(feeKey.getName());
                feeValueVos.add(feeValueVo);
            }
        }


        //查询房间租期列表
        LambdaQueryWrapper<RoomLeaseTerm> roomLeaseTermQueryWrapper = new LambdaQueryWrapper<>();
        roomLeaseTermQueryWrapper.eq(RoomLeaseTerm::getRoomId,id);
        List<RoomLeaseTerm> leaseTermList = roomLeaseTermService.list(roomLeaseTermQueryWrapper);
        ArrayList<LeaseTerm> leaseTerms = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(leaseTermList)){
            for (RoomLeaseTerm roomLeaseTerm : leaseTermList) {
                LeaseTerm leaseTerm = new LeaseTerm();
                LeaseTerm Term = leaseTermService.getById(roomLeaseTerm.getLeaseTermId());
                BeanUtils.copyProperties(Term,leaseTerm);
                leaseTerms.add(leaseTerm);
            }
        }

        BeanUtils.copyProperties(roomInfo,roomDetailVo);
        roomDetailVo.setApartmentItemVo(apartmentItemVo);
        roomDetailVo.setGraphVoList(graphVos);
        roomDetailVo.setAttrValueVoList(attrValueVos);
        roomDetailVo.setFacilityInfoList(facilityInfos);
        roomDetailVo.setLabelInfoList(labelInfos);
        roomDetailVo.setPaymentTypeList(paymentInfos);
        roomDetailVo.setFeeValueVoList(feeValueVos);
        roomDetailVo.setLeaseTermList(leaseTerms);


        /**
         * 查看房间详情，相当于用户浏览了该房间，此时，应该在浏览历史记录中添加用户的浏览历史
         * ⭐⭐⭐⭐⭐注意：
         *         当前方法主要作用是获取房间详情
         *         而保存浏览历史可能会影响当前方法的响应时间
         *         故应做异步操作：
         *              1、在savaHistory方法上，标注@Async注解，则执行该方法时，会开启一个新的线程执行
         *              2、在启动类上标注@EnableAsync，开启异步操作
         */
        browsingHistoryService.saveHistory(LoginUserHolder.getLoginUser().getUserId(),id);

        return roomDetailVo;
    }

    /**
     * 根据公寓id查询房间列表
     * @param page
     * @param id
     * @return
     */
    @Override
    public IPage<RoomItemVo> pageItemByApartmentId(Page<RoomItemVo> page, Long id) {
        return roomInfoMapper.pageItemByApartmentId(page,id);
    }
}




