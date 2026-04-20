package com.chen.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.common.exception.LeaseException;
import com.chen.lease.common.result.ResultCodeEnum;
import com.chen.lease.model.entity.*;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.admin.mapper.ApartmentInfoMapper;
import com.chen.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import com.chen.lease.web.admin.vo.fee.FeeValueVo;
import com.chen.lease.web.admin.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【apartment_info(公寓信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo>
        implements ApartmentInfoService {

    /**
     * 公寓&配套关联表Service
     */
    @Autowired
    private ApartmentFacilityService apartmentFacilityService;

    /**
     * 公寓标签关联表Service
     */
    @Autowired
    private ApartmentLabelService apartmentLabelService;

    /**
     * 公寓杂费值关联表Service
     */
    @Autowired
    private ApartmentFeeValueService apartmentFeeValueService;

    /**
     * 图片信息表Service
     */
    @Autowired
    private GraphInfoService graphInfoService;

    /**
     * 标签信息表Service
     */
    @Autowired
    private LabelInfoService labelInfoService;

    /**
     * 配套信息表Service
     */
    @Autowired
    private FacilityInfoService facilityInfoService;

    /**
     * 杂项费用值表Service
     */
    @Autowired
    private FeeValueService feeValueService;

    /**
     * 杂项费用名称表Service
     */
    @Autowired
    private FeeKeyService feeKeyService;

    /**
     * 房间信息表Service
     */
    @Lazy  //解决循环依赖问题
    @Autowired
    private RoomInfoService roomInfoService;



    /**
     * 保存或更新公寓信息
     *      处理逻辑：
     *          1、判断当前apartmentSubmitVo是否存在id
     *          2、调用通用方法（saveOrUpdate）保存或更新公寓基本信息
     *          3、
     *              存在：
     *                  3.1更新公寓信息：
     *                      3.1.1先删除公寓配套、公寓标签、公寓杂费值、公寓图片
     *          4、插入公寓配套、公寓标签、公寓杂费值、公寓图片
     *
     * @param apartmentSubmitVo 公寓基本信息和公寓配套、公寓标签、公寓杂费值、公寓图片的组合实体
     */
    @Override
    public void saveOrUpdateApartment(ApartmentSubmitVo apartmentSubmitVo) {
        //获取是否是更新操作
        boolean isUpdate = apartmentSubmitVo.getId()!=null;

        //调用通用方法保存或更新公寓基本信息
        super.saveOrUpdate(apartmentSubmitVo);

        //判断是否更新
        if(isUpdate){
            //1、删除公寓配套
                //条件构造器
            LambdaQueryWrapper<ApartmentFacility> facilityQueryWrapper = new LambdaQueryWrapper<>();
                //设置条件：公寓&配套关联表的公寓id等于当前公寓id
            facilityQueryWrapper.eq(ApartmentFacility::getApartmentId,apartmentSubmitVo.getId());
                //执行删除关联关系
            apartmentFacilityService.remove(facilityQueryWrapper);

            //2、删除公寓标签
            LambdaQueryWrapper<ApartmentLabel> labelQueryWrapper = new LambdaQueryWrapper<>();

            labelQueryWrapper.eq(ApartmentLabel::getApartmentId,apartmentSubmitVo.getId());

            apartmentLabelService.remove(labelQueryWrapper);

            //3、删除公寓杂费值
            LambdaQueryWrapper<ApartmentFeeValue> feeValueQueryWrapper = new LambdaQueryWrapper<>();

            feeValueQueryWrapper.eq(ApartmentFeeValue::getApartmentId,apartmentSubmitVo.getId());

            apartmentFeeValueService.remove(feeValueQueryWrapper);

            //4、删除公寓图片
                //条件构造器
            LambdaQueryWrapper<GraphInfo> graphInfoQueryWrapper = new LambdaQueryWrapper<>();
                //设置条件：
                    //1、GraphInfo中的itemType（枚举）要为Apartment
            graphInfoQueryWrapper.eq(GraphInfo::getItemType, ItemType.APARTMENT);
                    //2、GraphInfo中的itemId（Long）要为当前公寓id
            graphInfoQueryWrapper.eq(GraphInfo::getItemId,apartmentSubmitVo.getId());

                //执行删除
            graphInfoService.remove(graphInfoQueryWrapper);

        }

        //1、插入公寓配套
            //获取前端传入的公寓信息中的公寓配套id的List
        List<Long> facilityInfoIdList = apartmentSubmitVo.getFacilityInfoIds();
            //判断公寓配套id的List是否为空
        if(CollectionUtils.isNotEmpty(facilityInfoIdList)){

            List<ApartmentFacility> apartmentFacilityList = new ArrayList<>();

            //如果不为空，则遍历公寓配套id的List
            for (Long facilityInfoId : facilityInfoIdList) {
                //创建公寓&配套关联表对象
                ApartmentFacility apartmentFacility = new ApartmentFacility();

                //设置公寓&配套关联表对象的公寓id
                apartmentFacility.setApartmentId(apartmentSubmitVo.getId());
                //设置公寓&配套关联表对象的配套id
                apartmentFacility.setFacilityId(facilityInfoId);

                //将公寓&配套关联表对象添加到List中
                apartmentFacilityList.add(apartmentFacility);
            }

            //批量插入公寓&配套关联表
            apartmentFacilityService.saveBatch(apartmentFacilityList);
        }

        //2、插入公寓标签
        List<Long> labelIdList = apartmentSubmitVo.getLabelIds();

        if(CollectionUtils.isNotEmpty(labelIdList)){

            List<ApartmentLabel> apartmentLabelList = new ArrayList<>();

            for (Long labelId : labelIdList) {
                ApartmentLabel apartmentLabel = new ApartmentLabel();

                apartmentLabel.setApartmentId(apartmentSubmitVo.getId());
                apartmentLabel.setLabelId(labelId);

                apartmentLabelList.add(apartmentLabel);
            }

            apartmentLabelService.saveBatch(apartmentLabelList);
        }

        //3、插入公寓杂费值
        List<Long> feeValueIdList = apartmentSubmitVo.getFeeValueIds();

        if(CollectionUtils.isNotEmpty(feeValueIdList)){

            List<ApartmentFeeValue> apartmentFeeValueList = new ArrayList<>();

            for (Long feeValueId : feeValueIdList) {
                ApartmentFeeValue apartmentFeeValue = new ApartmentFeeValue();

                apartmentFeeValue.setApartmentId(apartmentSubmitVo.getId());
                apartmentFeeValue.setFeeValueId(feeValueId);

                apartmentFeeValueList.add(apartmentFeeValue);
            }

            apartmentFeeValueService.saveBatch(apartmentFeeValueList);
        }

        //4、插入公寓图片
        List<GraphVo> graphIdList = apartmentSubmitVo.getGraphVoList();

        if(CollectionUtils.isNotEmpty(graphIdList)){
            ArrayList<GraphInfo> graphInfoList = new ArrayList<>();

            for (GraphVo graphId : graphIdList) {
                GraphInfo graphInfo = new GraphInfo();

                //设置图片所属对象类型
                graphInfo.setItemType(ItemType.APARTMENT);
                //设置图片所属对象id（公寓ID）
                graphInfo.setItemId(apartmentSubmitVo.getId());
                //设置图片URL
                graphInfo.setUrl(graphId.getUrl());

                graphInfoList.add(graphInfo);
            }

            graphInfoService.saveBatch(graphInfoList);
        }
    }


    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;

    /**
     * ⭐⭐⭐根据条件分页查询公寓列表
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return IPage<ApartmentItemVo>
     */
    @Override
    public IPage<ApartmentItemVo> pageItem(Page<ApartmentItemVo> page, ApartmentQueryVo queryVo) {

        IPage<ApartmentItemVo> result = apartmentInfoMapper.pageItem(page,queryVo);

        return result;
    }


    /**
     * ⭐⭐⭐根据id获取公寓详细信息
     * @param id 公寓id
     * @return ApartmentDetailVo
     */
    @Override
    public ApartmentDetailVo getDetailById(Long id){

        ApartmentDetailVo apartmentDetailVo = new ApartmentDetailVo();

        //1、查询公寓基本信息
        ApartmentInfo apartmentInfo = super.getById(id);

        //2、查询公寓图片列表
            //创建一个ApartmentDetailVo中需要的图片列表
        List<GraphVo> graphVoList = new ArrayList<>();
            //对GraphInfo表设置查询条件
        LambdaQueryWrapper<GraphInfo> graphInfoQueryWrapper = new LambdaQueryWrapper<>();
            //GraphInfo中的itemType（枚举）要为Apartment
            //GraphInfo中的itemId（Long）要为当前公寓id
        graphInfoQueryWrapper.eq(GraphInfo::getItemType,ItemType.APARTMENT);
        graphInfoQueryWrapper.eq(GraphInfo::getItemId,apartmentInfo.getId());
            //查询GraphInfo表，获得GraphInfo表对象的List
        List<GraphInfo> graphInfoList = graphInfoService.list(graphInfoQueryWrapper);
            //如果GraphInfo表对象的List不为空，则遍历GraphInfo表对象的List
        if(CollectionUtils.isNotEmpty(graphInfoList)){
            for (GraphInfo graphInfo : graphInfoList) {
                    //创建GraphVo对象
                GraphVo graphVo = new GraphVo();
                    //将GraphInfo对象中的name和url赋值给GraphVo对象
                graphVo.setName(graphInfo.getName());
                graphVo.setUrl(graphInfo.getUrl());
                    //将GraphVo对象添加到ApartmentDetailVo中需要的图片列表中
                graphVoList.add(graphVo);
            }
        }

        //3、查询公寓标签列表
            //创建一个ApartmentDetailVo中需要的标签列表
        List<LabelInfo> labelInfoList = new ArrayList<>();

            //对公寓&标签表设置查询条件
        LambdaQueryWrapper<ApartmentLabel> apartmentLabelQueryWrapper = new LambdaQueryWrapper<>();

            //公寓&标签表中的公寓id要等于当前公寓id
        apartmentLabelQueryWrapper.eq(ApartmentLabel::getApartmentId,apartmentInfo.getId());
            //查询公寓&标签表，获得公寓&标签表对象的List
        List<ApartmentLabel> apartmentLabelList = apartmentLabelService.list(apartmentLabelQueryWrapper);
            //如果公寓&标签表对象的List不为空，则遍历公寓&标签表对象的List
        if(CollectionUtils.isNotEmpty(apartmentLabelList)){
            for (ApartmentLabel apartmentLabel : apartmentLabelList) {
                    //获得当前公寓&标签表对象中的标签id
                Long labelId = apartmentLabel.getLabelId();
                    //根据标签id在LabelInfo表中查询标签信息
                LabelInfo labelInfo = labelInfoService.getById(labelId);
                    //将标签信息添加到ApartmentDetailVo中需要的标签列表中
                labelInfoList.add(labelInfo);
            }
        }

        //4、查询公寓配套列表
            //创建一个ApartmentDetailVo中需要的配套列表
        List<FacilityInfo> facilityInfoList = new ArrayList<>();
            //对公寓&配套表设置查询条件
        LambdaQueryWrapper<ApartmentFacility> apartmentFacilityQueryWrapper = new LambdaQueryWrapper<>();
            //公寓&配套表中的公寓id要等于当前公寓id
        apartmentFacilityQueryWrapper.eq(ApartmentFacility::getApartmentId,apartmentInfo.getId());
            //查询公寓&配套表，获得公寓&配套表对象的List
        List<ApartmentFacility> apartmentFacilityList = apartmentFacilityService.list(apartmentFacilityQueryWrapper);

        System.err.println(apartmentFacilityList.size());

            //如果公寓&配套表对象的List不为空，则遍历公寓&配套表对象的List
        if(CollectionUtils.isNotEmpty(apartmentFacilityList)){
            for (ApartmentFacility apartmentFacility : apartmentFacilityList) {
                    //获得当前公寓&配套表对象中的配套id
                Long facilityId = apartmentFacility.getFacilityId();
                    //根据配套id在FacilityInfo表中查询配套信息
                FacilityInfo facilityInfo = facilityInfoService.getById(facilityId);
                    //将配套信息添加到ApartmentDetailVo中需要的配套列表中
                facilityInfoList.add(facilityInfo);
            }
        }


        //5、查询公寓杂费值列表
            //创建一个ApartmentDetailVo中需要的杂费值列表
        List<FeeValueVo> feeValueVoList = new ArrayList<>();
            //对公寓&杂费值表设置查询条件
        LambdaQueryWrapper<ApartmentFeeValue> apartmentFeeValueQueryWrapper = new LambdaQueryWrapper<>();
            //公寓&杂费值表中的公寓id要等于当前公寓id
        apartmentFeeValueQueryWrapper.eq(ApartmentFeeValue::getApartmentId,apartmentInfo.getId());
            //查询公寓&杂费值表，获得公寓&杂费值表对象的List
        List<ApartmentFeeValue> apartmentFeeValueList = apartmentFeeValueService.list(apartmentFeeValueQueryWrapper);
            //如果公寓&杂费值表对象的List不为空，则遍历公寓&杂费值表对象的List
        if(CollectionUtils.isNotEmpty(apartmentFeeValueList)){
            for (ApartmentFeeValue apartmentFeeValue : apartmentFeeValueList) {
                    //获得当前公寓&杂费值表对象中的杂费值id
                Long feeValueId = apartmentFeeValue.getFeeValueId();
                    //根据杂费值id在FeeValue表中查询杂费值信息
                FeeValue feeValue = feeValueService.getById(feeValueId);
                    //创建FeeValueVo对象
                FeeValueVo feeValueVo = new FeeValueVo();
                    //将FeeValue对象中的name和value赋值给FeeValueVo对象
                BeanUtils.copyProperties(feeValue,feeValueVo);
                    //获得当前feeValue对象中的feeKeyId
                Long feeKeyId = feeValue.getFeeKeyId();
                    //根据feeKeyId在FeeKey表中查询feeKey信息
                FeeKey feeKey = feeKeyService.getById(feeKeyId);
                    //获得当前feeKey对象中的name(杂费名称)
                String feeKeyName = feeKey.getName();
                    //将杂费名称赋值给FeeValueVo对象中的feeKeyName属性
                feeValueVo.setFeeKeyName(feeKeyName);
                    //将FeeValueVo对象添加到ApartmentDetailVo中需要的杂费值列表中
                feeValueVoList.add(feeValueVo);
            }
        }


        //6、组合公寓信息
        BeanUtils.copyProperties(apartmentInfo,apartmentDetailVo);
        apartmentDetailVo.setGraphVoList(graphVoList);
        apartmentDetailVo.setLabelInfoList(labelInfoList);
        apartmentDetailVo.setFacilityInfoList(facilityInfoList);
        apartmentDetailVo.setFeeValueVoList(feeValueVoList);

        return apartmentDetailVo;
    }

    /**
     * 根据id删除公寓
     * @param id 公寓id
     */
    @Override
    public void removeApartmentById(Long id) {


        //查询公寓房间数量
            //创建RoomInfo条件构造器
        LambdaQueryWrapper<RoomInfo> roomInfoQueryWrapper = new LambdaQueryWrapper<>();
            //设置条件：apartmentId为当前公寓id
        roomInfoQueryWrapper.eq(RoomInfo::getApartmentId,id);
            //执行查询
        long count = roomInfoService.count(roomInfoQueryWrapper);

        if(count > 0){
            //抛出项目业务异常： ADMIN_APARTMENT_DELETE_ERROR：公寓删除失败，公寓下存在房间
            throw new LeaseException(ResultCodeEnum. ADMIN_APARTMENT_DELETE_ERROR);
        }

        //1、删除公寓基本信息
        super.removeById(id);

        //2、删除公寓图片
            //创建GraphInfo条件构造器
        LambdaQueryWrapper<GraphInfo> graphInfoQueryWrapper = new LambdaQueryWrapper<>();
            //设置条件：itemType为APARTMENT，itemId为当前公寓id
        graphInfoQueryWrapper.eq(GraphInfo::getItemType,ItemType.APARTMENT);
        graphInfoQueryWrapper.eq(GraphInfo::getItemId,id);
            //执行删除
        graphInfoService.remove(graphInfoQueryWrapper);

        //3、删除公寓标签
            //创建ApartmentLabel条件构造器
        LambdaQueryWrapper<ApartmentLabel> apartmentLabelQueryWrapper = new LambdaQueryWrapper<>();
            //设置条件：apartmentId为当前公寓id
        apartmentLabelQueryWrapper.eq(ApartmentLabel::getApartmentId,id);
            //执行删除
        apartmentLabelService.remove(apartmentLabelQueryWrapper);

        //4、删除公寓配套
            //创建ApartmentFacility条件构造器
        LambdaQueryWrapper<ApartmentFacility> apartmentFacilityQueryWrapper = new LambdaQueryWrapper<>();
            //设置条件：apartmentId为当前公寓id
        apartmentFacilityQueryWrapper.eq(ApartmentFacility::getApartmentId,id);
            //执行删除
        apartmentFacilityService.remove(apartmentFacilityQueryWrapper);

        //5、删除公寓杂费值
            //创建ApartmentFeeValue条件构造器
        LambdaQueryWrapper<ApartmentFeeValue> apartmentFeeValueQueryWrapper = new LambdaQueryWrapper<>();
            //设置条件：apartmentId为当前公寓id
        apartmentFeeValueQueryWrapper.eq(ApartmentFeeValue::getApartmentId,id);
            //执行删除
        apartmentFeeValueService.remove(apartmentFeeValueQueryWrapper);

    }
}




