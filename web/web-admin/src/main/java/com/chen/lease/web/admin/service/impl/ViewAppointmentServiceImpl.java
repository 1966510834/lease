package com.chen.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chen.lease.model.entity.ViewAppointment;
import com.chen.lease.web.admin.mapper.ViewAppointmentMapper;
import com.chen.lease.web.admin.service.ViewAppointmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.admin.vo.appointment.AppointmentQueryVo;
import com.chen.lease.web.admin.vo.appointment.AppointmentVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liubo
 * @description 针对表【view_appointment(预约看房信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class ViewAppointmentServiceImpl extends ServiceImpl<ViewAppointmentMapper, ViewAppointment>
        implements ViewAppointmentService {


    @Autowired
    private ViewAppointmentMapper viewAppointmentMapper;

    /**
     * 根据条件分页查询预约看房信息
     * @param page 分页对象
     * @param queryVo 查询条件实体
     * @return IPage<AppointmentVo>
     */
    @Override
    public IPage<AppointmentVo> pageView(IPage<AppointmentVo> page, AppointmentQueryVo queryVo) {
        return viewAppointmentMapper.pageView(page,queryVo);
    }
}




