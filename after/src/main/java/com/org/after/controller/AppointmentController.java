package com.org.after.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.Appointment;
import com.org.after.service.IAppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private IAppointmentService appointmentService;


    // 1. 提交预约 (家属用)
    @PostMapping
    public Result<?> add(@RequestBody Appointment appointment) {
        appointment.setStatus(0); // 默认为待处理
        appointment.setCreateTime(DateUtil.date().toLocalDateTime());
        appointmentService.save(appointment);
        return Result.success("提交成功");
    }

    // 2. 分页查询 (护工/管理员用)
    @GetMapping("/page")
    public Result<Page<Appointment>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        // 如果前端传了状态，就按状态查；没传就查所有
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        // 未处理的排在前面
        wrapper.orderByAsc(Appointment::getStatus).orderByDesc(Appointment::getCreateTime);
        return Result.success(appointmentService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 3. 审核预约 (护工用)
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Appointment appointment) {
        // appointment 包含: appointId, status (1同意/2拒绝)
        appointment.setHandleTime(DateUtil.date().toLocalDateTime());
        appointmentService.updateById(appointment);
        return Result.success("处理完成");
    }

    // 4. 删除 (管理员用)
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        appointmentService.removeById(id);
        return Result.success();
    }

    // 查询我的预约 (需登录)
    @GetMapping("/my")
    public Result<?> myAppointments(@RequestParam Long userId) {
        return Result.success(appointmentService.query().eq("user_id", userId).list());
    }
}