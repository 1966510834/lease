package com.chen.lease.web.admin.service;

import com.chen.lease.model.entity.ApartmentInfo;
import com.chen.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author liubo
* @description 针对表【apartment_info(公寓信息表)】的数据库操作Service
* @createDate 2023-07-24 15:48:00
*/
public interface ApartmentInfoService extends IService<ApartmentInfo> {

    /**
     * 保存或更新公寓信息
     * @param apartmentSubmitVo 公寓基本信息和公寓配套、公寓标签、公寓杂费值、公寓图片的组合实体
     */
    void saveOrUpdateApartment(ApartmentSubmitVo apartmentSubmitVo);

    /**
     * 根据条件分页查询公寓列表
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return IPage<ApartmentItemVo>
     */
    IPage<ApartmentItemVo> pageItem(Page<ApartmentItemVo> page, ApartmentQueryVo queryVo);

    /**
     * 根据id查询公寓详情
     * @param id 公寓id
     * @return ApartmentDetailVo
     */
    ApartmentDetailVo getDetailById(Long id);

    /**
     * 根据id删除公寓信息
     * @param id
     */
    void removeApartmentById(Long id);
}
