package com.org.after.service.impl;

import com.org.after.entity.Appointment;
import com.org.after.mapper.AppointmentMapper;
import com.org.after.service.IAppointmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 预约申请表 服务实现类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements IAppointmentService {

}
