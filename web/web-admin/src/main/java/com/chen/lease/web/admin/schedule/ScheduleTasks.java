package com.chen.lease.web.admin.schedule;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.chen.lease.model.entity.LeaseAgreement;
import com.chen.lease.model.enums.LeaseStatus;
import com.chen.lease.web.admin.service.LeaseAgreementService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @description:定时任务类
 * @author: chen
 * @date: 2026/4/15 13:28
 */
@Component
public class ScheduleTasks {

    private LeaseAgreementService service;


    /**
     * 定时检查租约是否应改为已到期
     */
    @Scheduled(cron = "0 0 0 * * *") //每天0点执行
    public void checkLeaseStatus(){
        LambdaUpdateWrapper<LeaseAgreement> leaseAgreementUpdateWrapper = new LambdaUpdateWrapper<>();
        leaseAgreementUpdateWrapper.in(LeaseAgreement::getStatus, LeaseStatus.SIGNED,LeaseStatus.WITHDRAWING);
        leaseAgreementUpdateWrapper.le(LeaseAgreement::getLeaseEndDate,new Date());
        leaseAgreementUpdateWrapper.set(LeaseAgreement::getStatus,LeaseStatus.EXPIRED);

        service.update(leaseAgreementUpdateWrapper);
    }
}
