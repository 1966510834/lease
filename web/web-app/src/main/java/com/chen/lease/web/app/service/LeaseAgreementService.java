package com.chen.lease.web.app.service;

import com.chen.lease.model.entity.LeaseAgreement;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chen.lease.model.enums.LeaseStatus;
import com.chen.lease.web.app.vo.agreement.AgreementDetailVo;
import com.chen.lease.web.app.vo.agreement.AgreementItemVo;

import java.util.List;

/**
* @author liubo
* @description 针对表【lease_agreement(租约信息表)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface LeaseAgreementService extends IService<LeaseAgreement> {



    /**
     * 查询个人租约信息基本信息列表
     * @param phone 用户手机号
     * @return
     */
    List<AgreementItemVo> listItem(String phone);

    /**
     * 根据租约id获取租约详细信息
     * @param id
     * @return
     */
    AgreementDetailVo getDetailById(Long id);

    /**
     * 根据id更新租约状态
     * @param id 租约id
     * @param leaseStatus 租约新状态
     */
    void updateStatusById(Long id, LeaseStatus leaseStatus);

}
