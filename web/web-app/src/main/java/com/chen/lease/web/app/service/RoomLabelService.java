package com.chen.lease.web.app.service;

import com.chen.lease.model.entity.LabelInfo;
import com.chen.lease.model.entity.RoomLabel;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.ArrayList;

/**
* @author liubo
* @description 针对表【room_label(房间&标签关联表)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface RoomLabelService extends IService<RoomLabel> {

    /**
     * 根据房间id查询标签列表
     * @param roomId
     * @return
     */
    ArrayList<LabelInfo> getLabelInfoListByRoomId(Long roomId);
}
