package com.chen.lease.web.app.service;

import com.chen.lease.model.entity.GraphInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.app.vo.graph.GraphVo;

import java.util.ArrayList;

/**
* @author liubo
* @description 针对表【graph_info(图片信息表)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface GraphInfoService extends IService<GraphInfo> {


    /**
     * 根据图片类型和图片所属对象id查询图片列表
     * @param itemType 图片类型（1：公寓  2：房间）
     * @param itemId  图片所属对象id
     * @return
     */
    ArrayList<GraphVo> getGraphVoListByItemTypeAndItemId(ItemType itemType,Long itemId);
}
