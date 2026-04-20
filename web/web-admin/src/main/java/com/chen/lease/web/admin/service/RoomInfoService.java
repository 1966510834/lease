package com.chen.lease.web.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.model.entity.RoomInfo;
import com.chen.lease.web.admin.mapper.RoomInfoMapper;
import com.chen.lease.web.admin.vo.room.RoomDetailVo;
import com.chen.lease.web.admin.vo.room.RoomItemVo;
import com.chen.lease.web.admin.vo.room.RoomQueryVo;
import com.chen.lease.web.admin.vo.room.RoomSubmitVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author liubo
* @description 针对表【room_info(房间信息表)】的数据库操作Service
* @createDate 2023-07-24 15:48:00
*/
public interface RoomInfoService extends IService<RoomInfo> {


    /**
     * 保存或更新房间信息
     * @param roomSubmitVo 前端传来的
     *                          房间信息和
     *                          房间图片列表、属性信息列表、配套信息列表、
     *                          标签信息列表、支付方式列表、可选租期列表
     *                     的组合实体
     */
    void saveOrUpdateRoom(RoomSubmitVo roomSubmitVo);


    /**
     * 根据条件分页查询房间列表
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return
     */
    IPage<RoomItemVo> pageItem(Page<RoomItemVo> page, RoomQueryVo queryVo);

    /**
     * 根据id获取房间详细信息
     * @param id 房间id
     * @return 房间详细信息实体
     */
    RoomDetailVo getDetailById(Long id);


    /**
     * 根据id删除房间信息
     * @param id 房间id
     */
    void removeRoomById(Long id);

}
