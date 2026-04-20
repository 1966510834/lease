package com.chen.lease.web.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.model.entity.BrowsingHistory;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chen.lease.web.app.vo.history.HistoryItemVo;

/**
* @author liubo
* @description 针对表【browsing_history(浏览历史)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface BrowsingHistoryService extends IService<BrowsingHistory> {

    /**
     * 分页查询当前用户浏览历史列表
     * @param page
     * @param userId
     * @return
     */
    IPage<HistoryItemVo> pageItem(Page<HistoryItemVo> page, Long userId);


    /**
     * 保存当前用户对当前房间的浏览历史
     * @param userId 当前用户id
     * @param roomId 当前房间id
     */
    void saveHistory(Long userId,Long roomId);
}
