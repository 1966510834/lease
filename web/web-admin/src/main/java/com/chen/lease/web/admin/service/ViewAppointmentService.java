package com.chen.lease.web.admin.service;

import com.chen.lease.model.entity.ViewAppointment;
import com.chen.lease.web.admin.vo.appointment.AppointmentQueryVo;
import com.chen.lease.web.admin.vo.appointment.AppointmentVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author liubo
* @description 针对表【view_appointment(预约看房信息表)】的数据库操作Service
* @createDate 2023-07-24 15:48:00
*/
public interface ViewAppointmentService extends IService<ViewAppointment> {

    /**
     * 根据条件分页查询预约看房信息
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return IPage<AppointmentVo>
     */
    IPage<AppointmentVo> pageView(IPage<AppointmentVo> page, AppointmentQueryVo queryVo);

}
