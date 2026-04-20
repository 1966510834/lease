package com.chen.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.model.entity.GraphInfo;
import com.chen.lease.model.enums.ItemType;
import com.chen.lease.web.app.service.GraphInfoService;
import com.chen.lease.web.app.mapper.GraphInfoMapper;
import com.chen.lease.web.app.vo.graph.GraphVo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
* @author liubo
* @description 针对表【graph_info(图片信息表)】的数据库操作Service实现
* @createDate 2023-07-26 11:12:39
*/
@Service
public class GraphInfoServiceImpl extends ServiceImpl<GraphInfoMapper, GraphInfo>
    implements GraphInfoService{

    @Override
    public ArrayList<GraphVo> getGraphVoListByItemTypeAndItemId(ItemType itemType, Long itemId) {

        ArrayList<GraphVo> graphVos = new ArrayList<>();

        LambdaQueryWrapper<GraphInfo> graphInfoQueryWrapper = new LambdaQueryWrapper<>();
        graphInfoQueryWrapper.eq(GraphInfo::getItemType, itemType);
        graphInfoQueryWrapper.eq(GraphInfo::getItemId,itemId);
        List<GraphInfo> graphInfoList = super.list(graphInfoQueryWrapper);

        if(!CollectionUtils.isEmpty(graphInfoList)){
            for (GraphInfo graphInfo : graphInfoList) {
                GraphVo graphVo = new GraphVo();
                graphVo.setName(graphInfo.getName());
                graphVo.setUrl(graphInfo.getUrl());

                graphVos.add(graphVo);
            }
        }

        return graphVos;
    }
}




