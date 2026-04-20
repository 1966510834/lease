package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.model.entity.LabelInfo;
import com.chen.lease.model.entity.RoomLabel;
import com.chen.lease.web.app.service.LabelInfoService;
import com.chen.lease.web.app.service.RoomLabelService;
import com.chen.lease.web.app.mapper.RoomLabelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author liubo
* @description 针对表【room_label(房间&标签关联表)】的数据库操作Service实现
* @createDate 2023-07-26 11:12:39
*/
@Service
public class RoomLabelServiceImpl extends ServiceImpl<RoomLabelMapper, RoomLabel>
    implements RoomLabelService{

    @Autowired
    private LabelInfoService labelInfoService;

    /**
     * 根据房间id查询标签列表
     * @param roomId
     * @return
     */
    @Override
    public ArrayList<LabelInfo> getLabelInfoListByRoomId(Long roomId) {

        ArrayList<LabelInfo> labelInfos = new ArrayList<>();

        LambdaQueryWrapper<RoomLabel> roomLabelQueryWrapper = new LambdaQueryWrapper<>();
        roomLabelQueryWrapper.eq(RoomLabel::getRoomId,roomId);
        List<RoomLabel> roomLabelList = super.list(roomLabelQueryWrapper);

        if(CollectionUtils.isNotEmpty(roomLabelList)){
            for (RoomLabel roomLabel : roomLabelList) {
                LabelInfo labelInfo = labelInfoService.getById(roomLabel.getLabelId());
                labelInfos.add(labelInfo);
            }
        }
        return labelInfos;
    }
}




