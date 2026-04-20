package com.chen.lease.web.admin.mapper;

import com.chen.lease.model.entity.LeaseAgreement;
import com.chen.lease.web.admin.vo.agreement.AgreementQueryVo;
import com.chen.lease.web.admin.vo.agreement.AgreementVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
* @author liubo
* @description 针对表【lease_agreement(租约信息表)】的数据库操作Mapper
* @createDate 2023-07-24 15:48:00
* @Entity com.atguigu.lease.model.LeaseAgreement
*/
public interface LeaseAgreementMapper extends BaseMapper<LeaseAgreement> {

    /**
     * 根据条件分页查询租约信息
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return IPage<AgreementVo>
     */
    IPage<AgreementVo> pageAgreement(IPage<AgreementVo> page, AgreementQueryVo queryVo);
}




