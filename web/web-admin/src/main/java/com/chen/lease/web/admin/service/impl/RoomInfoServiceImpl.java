package com.chen.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.model.entity.*;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.admin.mapper.RoomInfoMapper;
import com.chen.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.admin.vo.attr.AttrValueVo;
import com.chen.lease.web.admin.vo.graph.GraphVo;
import com.chen.lease.web.admin.vo.room.RoomDetailVo;
import com.chen.lease.web.admin.vo.room.RoomItemVo;
import com.chen.lease.web.admin.vo.room.RoomQueryVo;
import com.chen.lease.web.admin.vo.room.RoomSubmitVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【room_info(房间信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo>
        implements RoomInfoService {

    /**
     * 图片信息表Service
     */
    @Autowired
    private GraphInfoService graphInfoService;

    /**
     * 房间&基本属性值关联表Service
     */
    @Autowired
    private RoomAttrValueService roomAttrValueService;

    /**
     * 房间&配套关联表Service
     */
    @Autowired
    private RoomFacilityService roomFacilityService;

    /**
     * 房间&标签关联表Service
     */
    @Autowired
    private RoomLabelService roomLabelService;

    /**
     * 房间&支付方式关联表Service
     */
    @Autowired
    private RoomPaymentTypeService roomPaymentTypeService;

    /**
     * 房间租期管理表Service
     */
    @Autowired
    private RoomLeaseTermService roomLeaseTermService;

    /**
     * 属性值表Service
     */
    @Autowired
    private AttrValueService attrValueService;

    /**
     * 属性键表Service
     */
    @Autowired
    private AttrKeyService attrKeyService;

    /**
     * 配套信息表Service
     */
    @Autowired
    private FacilityInfoService facilityInfoService;

    /**
     * 标签信息表Service
     */
    @Autowired
    private LabelInfoService labelInfoService;

    /**
     * 支付方式表Service
     */
    @Autowired
    private PaymentTypeService paymentTypeService;

    /**
     * 租期管理表Service
     */
    @Autowired
    private LeaseTermService leaseTermService;

    /**
     * 公寓信息表Service
     */
    @Lazy  //解决循环依赖问题
    @Autowired
    private ApartmentInfoService apartmentInfoService;

    /**
     * 保存或更新房间信息
     * @param roomSubmitVo 前端传来的
     *                          房间信息和
     *                          房间图片列表、属性信息列表、配套信息列表、
     *                          标签信息列表、支付方式列表、可选租期列表
     *                     的组合实体
     */
    @Override
    public void saveOrUpdateRoom(RoomSubmitVo roomSubmitVo) {

        //获取前端传来的RoomSubmitVo对象中的id是否为空
        boolean isUpdate = roomSubmitVo.getId() != null;

        //如果id不为空，则更新房间信息
        if (isUpdate) {
            //1、删除房间图片列表
            LambdaQueryWrapper<GraphInfo> graphInfoQueryWrapper = new LambdaQueryWrapper<>();
            graphInfoQueryWrapper.eq(GraphInfo::getItemType, ItemType.ROOM);
            graphInfoQueryWrapper.eq(GraphInfo::getItemId,roomSubmitVo.getId());
            graphInfoService.remove(graphInfoQueryWrapper);

            //2、删除属性信息列表
            LambdaQueryWrapper<RoomAttrValue> roomAttrValueQueryWrapper = new LambdaQueryWrapper<>();
            roomAttrValueQueryWrapper.eq(RoomAttrValue::getRoomId,roomSubmitVo.getId());
            roomAttrValueService.remove(roomAttrValueQueryWrapper);

            //3、删除配套信息列表
            LambdaQueryWrapper<RoomFacility> roomFacilityQueryWrapper = new LambdaQueryWrapper<>();
            roomFacilityQueryWrapper.eq(RoomFacility::getRoomId,roomSubmitVo.getId());
            roomFacilityService.remove(roomFacilityQueryWrapper);

            //4、删除标签信息列表
            LambdaQueryWrapper<RoomLabel> roomLabelQueryWrapper = new LambdaQueryWrapper<>();
            roomLabelQueryWrapper.eq(RoomLabel::getRoomId,roomSubmitVo.getId());
            roomLabelService.remove(roomLabelQueryWrapper);

            //5、删除支付方式列表
            LambdaQueryWrapper<RoomPaymentType> roomPaymentTypeQueryWrapper = new LambdaQueryWrapper<>();
            roomPaymentTypeQueryWrapper.eq(RoomPaymentType::getRoomId,roomSubmitVo.getId());
            roomPaymentTypeService.remove(roomPaymentTypeQueryWrapper);

            //6、删除可选租期列表
            LambdaQueryWrapper<RoomLeaseTerm> roomLeaseTermQueryWrapper = new LambdaQueryWrapper<>();
            roomLeaseTermQueryWrapper.eq(RoomLeaseTerm::getRoomId,roomSubmitVo.getId());
            roomLeaseTermService.remove(roomLeaseTermQueryWrapper);
        }

        //保存房间信息
            //1、保存或更新房间基本信息
        super.saveOrUpdate(roomSubmitVo); //只会保存或更新RoomInfo的房间基本信息

            //2、保存房间图片列表
        List<GraphVo> graphVoList = roomSubmitVo.getGraphVoList();
        if(CollectionUtils.isNotEmpty(graphVoList)){

            List<GraphInfo> graphInfoList = new ArrayList<>();

            for (GraphVo graphVo : graphVoList) {
                GraphInfo graphInfo = new GraphInfo();

                graphInfo.setUrl(graphVo.getUrl());
                graphInfo.setName(graphVo.getName());
                graphInfo.setItemType(ItemType.ROOM);
                graphInfo.setItemId(roomSubmitVo.getId());

                graphInfoList.add(graphInfo);
            }

            graphInfoService.saveBatch(graphInfoList);
        }

            //3、保存属性信息列表
        List<Long> attrValueIds = roomSubmitVo.getAttrValueIds();
        if(CollectionUtils.isNotEmpty(attrValueIds)){

            ArrayList<RoomAttrValue> roomAttrValues = new ArrayList<>();

            for (Long attrValueId : attrValueIds) {
                RoomAttrValue roomAttrValue = new RoomAttrValue();
                roomAttrValue.setRoomId(roomSubmitVo.getId());
                roomAttrValue.setAttrValueId(attrValueId);
                roomAttrValues.add(roomAttrValue);
            }

            roomAttrValueService.saveBatch(roomAttrValues);
        }

            //4、保存配套信息列表
        List<Long> facilityInfoIds = roomSubmitVo.getFacilityInfoIds();
        if(CollectionUtils.isNotEmpty(facilityInfoIds)){

            ArrayList<RoomFacility> roomFacilities = new ArrayList<>();

            for (Long facilityInfoId : facilityInfoIds) {
                RoomFacility roomFacility = new RoomFacility();

                roomFacility.setRoomId(roomSubmitVo.getId());
                roomFacility.setFacilityId(facilityInfoId);
                roomFacilities.add(roomFacility);
            }

            roomFacilityService.saveBatch(roomFacilities);

        }

            //5、保存标签信息列表
        List<Long> labelInfoIds = roomSubmitVo.getLabelInfoIds();
        if (CollectionUtils.isNotEmpty(labelInfoIds)){

            ArrayList<RoomLabel> roomLabels = new ArrayList<>();

            for (Long labelInfoId : labelInfoIds) {
                RoomLabel roomLabel = new RoomLabel();

                roomLabel.setRoomId(roomSubmitVo.getId());
                roomLabel.setLabelId(labelInfoId);
                roomLabels.add(roomLabel);
            }

            roomLabelService.saveBatch(roomLabels);
        }

            //6、保存支付方式列表
        List<Long> paymentTypeIds = roomSubmitVo.getPaymentTypeIds();
        if(CollectionUtils.isNotEmpty(paymentTypeIds)){

            ArrayList<RoomPaymentType> roomPaymentTypes = new ArrayList<>();

            for (Long paymentTypeId : paymentTypeIds) {
                RoomPaymentType roomPaymentType = new RoomPaymentType();

                roomPaymentType.setRoomId(roomSubmitVo.getId());
                roomPaymentType.setPaymentTypeId(paymentTypeId);
                roomPaymentTypes.add(roomPaymentType);
            }

            roomPaymentTypeService.saveBatch(roomPaymentTypes);
        }

            //7、保存可选租期列表
        List<Long> leaseTermIds = roomSubmitVo.getLeaseTermIds();
        if(CollectionUtils.isNotEmpty(leaseTermIds)){

            ArrayList<RoomLeaseTerm> roomLeaseTerms = new ArrayList<>();

            for (Long leaseTermId : leaseTermIds) {
                RoomLeaseTerm roomLeaseTerm = new RoomLeaseTerm();

                roomLeaseTerm.setRoomId(roomSubmitVo.getId());
                roomLeaseTerm.setLeaseTermId(leaseTermId);
                roomLeaseTerms.add(roomLeaseTerm);
            }

            roomLeaseTermService.saveBatch(roomLeaseTerms);
        }
    }


    @Autowired
    private RoomInfoMapper roomInfoMapper;

    /**
     * 根据条件分页查询房间列表
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return
     */
    @Override
    public IPage<RoomItemVo> pageItem(Page<RoomItemVo> page, RoomQueryVo queryVo) {
        IPage<RoomItemVo> result = roomInfoMapper.pageItem(page,queryVo);

        return result;
    }

    /**
     * 根据id获取房间详细信息
     * @param id 房间id
     * @return 房间详细信息实体
     */
    @Override
    public RoomDetailVo getDetailById(Long id) {

        RoomDetailVo roomDetailVo = new RoomDetailVo();

        //1、查询房间基本信息
        RoomInfo roomInfo = super.getById(id);

        //2、查询房间图片列表
        ArrayList<GraphVo> graphVos = new ArrayList<>();

        LambdaQueryWrapper<GraphInfo> graphInfoQueryWrapper = new LambdaQueryWrapper<>();
        graphInfoQueryWrapper.eq(GraphInfo::getItemType,ItemType.ROOM);
        graphInfoQueryWrapper.eq(GraphInfo::getItemId,id);

        List<GraphInfo> graphInfoList = graphInfoService.list(graphInfoQueryWrapper);

        if(CollectionUtils.isNotEmpty(graphInfoList)){
            for (GraphInfo graphInfo : graphInfoList) {

                GraphVo graphVo = new GraphVo();

                graphVo.setName(graphInfo.getName());
                graphVo.setUrl(graphInfo.getUrl());

                graphVos.add(graphVo);
            }
        }

        //3、查询属性信息列表
        ArrayList<AttrValueVo> attrValueVos = new ArrayList<>();

        LambdaQueryWrapper<RoomAttrValue> roomAttrValueQueryWrapper = new LambdaQueryWrapper<>();
        roomAttrValueQueryWrapper.eq(RoomAttrValue::getRoomId,id);
        List<RoomAttrValue> roomAttrValueList = roomAttrValueService.list(roomAttrValueQueryWrapper);

        if (CollectionUtils.isNotEmpty(roomAttrValueList)){
            for (RoomAttrValue roomAttrValue : roomAttrValueList) {

                AttrValueVo attrValueVo = new AttrValueVo();

                Long attrValueId = roomAttrValue.getAttrValueId();

                AttrValue attrValue = attrValueService.getById(attrValueId);

                AttrKey attrKey = attrKeyService.getById(attrValue.getAttrKeyId());

                attrValueVo.setName(attrValue.getName());
                attrValueVo.setAttrKeyId(attrValue.getAttrKeyId());
                attrValueVo.setAttrKeyName(attrKey.getName());
                attrValueVo.setId(attrValue.getId());

                attrValueVos.add(attrValueVo);
            }
        }

        //4、查询配套信息列表
        ArrayList<FacilityInfo> facilityInfos = new ArrayList<>();

        LambdaQueryWrapper<RoomFacility> roomFacilityQueryWrapper = new LambdaQueryWrapper<>();
        roomFacilityQueryWrapper.eq(RoomFacility::getRoomId,id);
        List<RoomFacility> roomFacilityList = roomFacilityService.list(roomFacilityQueryWrapper);

        if(CollectionUtils.isNotEmpty(roomFacilityList)){

            for (RoomFacility roomFacility : roomFacilityList) {

                FacilityInfo facilityInfo = new FacilityInfo();

                Long facilityId = roomFacility.getFacilityId();

                FacilityInfo facility = facilityInfoService.getById(facilityId);

                BeanUtils.copyProperties(facility,facilityInfo);

                facilityInfos.add(facilityInfo);
            }
        }

        //5、查询标签信息列表
        ArrayList<LabelInfo> labelInfos = new ArrayList<>();

        LambdaQueryWrapper<RoomLabel> roomLabelQueryWrapper = new LambdaQueryWrapper<>();
        roomLabelQueryWrapper.eq(RoomLabel::getRoomId,id);
        List<RoomLabel> roomLabelList = roomLabelService.list(roomLabelQueryWrapper);

        if(CollectionUtils.isNotEmpty(roomLabelList)){

            for (RoomLabel roomLabel : roomLabelList) {

                LabelInfo labelInfo = new LabelInfo();

                Long labelId = roomLabel.getLabelId();
                LabelInfo label = labelInfoService.getById(labelId);

                BeanUtils.copyProperties(label,labelInfo);

                labelInfos.add(labelInfo);
            }
        }

        //6、查询支付方式列表
        ArrayList<PaymentType> paymentTypes = new ArrayList<>();

        LambdaQueryWrapper<RoomPaymentType> roomPaymentTypeQueryWrapper = new LambdaQueryWrapper<>();
        roomPaymentTypeQueryWrapper.eq(RoomPaymentType::getRoomId,id);
        List<RoomPaymentType> paymentTypeList = roomPaymentTypeService.list(roomPaymentTypeQueryWrapper);

        if(CollectionUtils.isNotEmpty(paymentTypeList)){

            for (RoomPaymentType roomPaymentType : paymentTypeList) {

                PaymentType paymentType = new PaymentType();

                Long paymentTypeId = roomPaymentType.getPaymentTypeId();

                PaymentType payment = paymentTypeService.getById(paymentTypeId);

                BeanUtils.copyProperties(payment,paymentType);

                paymentTypes.add(paymentType);
            }
        }

        //7、查询可选租期列表
        ArrayList<LeaseTerm> leaseTerms = new ArrayList<>();

        LambdaQueryWrapper<RoomLeaseTerm> roomLeaseTermQueryWrapper = new LambdaQueryWrapper<>();
        roomLeaseTermQueryWrapper.eq(RoomLeaseTerm::getRoomId,id);
        List<RoomLeaseTerm> leaseTermList = roomLeaseTermService.list(roomLeaseTermQueryWrapper);

        if(CollectionUtils.isNotEmpty(leaseTermList)){

            for (RoomLeaseTerm roomLeaseTerm : leaseTermList) {

                LeaseTerm leaseTerm = new LeaseTerm();

                Long leaseTermId = roomLeaseTerm.getLeaseTermId();

                LeaseTerm lease = leaseTermService.getById(leaseTermId);

                BeanUtils.copyProperties(lease,leaseTerm);

                leaseTerms.add(leaseTerm);
            }

        }

        //8、查询所属公寓信息
        ApartmentInfo apartmentInfo = new ApartmentInfo();

        ApartmentInfo apartment = apartmentInfoService.getById(roomInfo.getApartmentId());
        BeanUtils.copyProperties(apartment,apartmentInfo);

        //9、组合
        BeanUtils.copyProperties(roomInfo,roomDetailVo);
        roomDetailVo.setGraphVoList(graphVos);
        roomDetailVo.setAttrValueVoList(attrValueVos);
        roomDetailVo.setFacilityInfoList(facilityInfos);
        roomDetailVo.setLabelInfoList(labelInfos);
        roomDetailVo.setPaymentTypeList(paymentTypes);
        roomDetailVo.setLeaseTermList(leaseTerms);
        roomDetailVo.setApartmentInfo(apartmentInfo);


        return roomDetailVo;
    }

    /**
     * 根据id删除房间信息
     * @param id 房间id
     */
    @Override
    public void removeRoomById(Long id) {
        //1.删除RoomInfo
        super.removeById(id);

        //2.删除graphInfoList
        LambdaQueryWrapper<GraphInfo> graphQueryWrapper = new LambdaQueryWrapper<>();
        graphQueryWrapper.eq(GraphInfo::getItemType, ItemType.ROOM);
        graphQueryWrapper.eq(GraphInfo::getItemId, id);
        graphInfoService.remove(graphQueryWrapper);

        //3.删除attrValueList
        LambdaQueryWrapper<RoomAttrValue> attrQueryWrapper = new LambdaQueryWrapper<>();
        attrQueryWrapper.eq(RoomAttrValue::getRoomId, id);
        roomAttrValueService.remove(attrQueryWrapper);

        //4.删除facilityInfoList
        LambdaQueryWrapper<RoomFacility> facilityQueryWrapper = new LambdaQueryWrapper<>();
        facilityQueryWrapper.eq(RoomFacility::getRoomId, id);
        roomFacilityService.remove(facilityQueryWrapper);

        //5.删除labelInfoList
        LambdaQueryWrapper<RoomLabel> labelQueryWrapper = new LambdaQueryWrapper<>();
        labelQueryWrapper.eq(RoomLabel::getRoomId, id);
        roomLabelService.remove(labelQueryWrapper);

        //6.删除paymentTypeList
        LambdaQueryWrapper<RoomPaymentType> paymentQueryWrapper = new LambdaQueryWrapper<>();
        paymentQueryWrapper.eq(RoomPaymentType::getRoomId, id);
        roomPaymentTypeService.remove(paymentQueryWrapper);

        //7.删除leaseTermList
        LambdaQueryWrapper<RoomLeaseTerm> termQueryWrapper = new LambdaQueryWrapper<>();
        termQueryWrapper.eq(RoomLeaseTerm::getRoomId, id);
        roomLeaseTermService.remove(termQueryWrapper);
    }
}




