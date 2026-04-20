package com.chen.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.model.entity.PaymentType;
import com.chen.lease.model.entity.RoomInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chen.lease.web.app.vo.room.RoomDetailVo;
import com.chen.lease.web.app.vo.room.RoomItemVo;
import com.chen.lease.web.app.vo.room.RoomQueryVo;

import java.util.List;

/**
* @author liubo
* @description 针对表【room_info(房间信息表)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface RoomInfoService extends IService<RoomInfo> {


    /**
     * 根据条件分页查询房间列表
     * @param page
     * @param queryVo
     * @return
     */
    IPage<RoomItemVo> pageRoomInfo(Page<RoomItemVo> page, RoomQueryVo queryVo);

    /**
     * 根据id获取房间的详细信息
     * @param id
     * @return
     */
    RoomDetailVo getDetailById(Long id);


    /**
     * 根据公寓id分页查询房间列表
     * @param page
     * @param id
     * @return
     */
    IPage<RoomItemVo> pageItemByApartmentId(Page<RoomItemVo> page, Long id);
}
