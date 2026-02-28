package com.org.after.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.LeaveApplication;
import com.org.after.service.ILeaveApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/leave")
public class LeaveApplicationController {

    @Autowired
    private ILeaveApplicationService leaveService;

    // 提交申请
    @PostMapping
    public Result<?> add(@RequestBody LeaveApplication leave) {
        leave.setStatus(0); // 待审批
        leave.setCreateTime(DateUtil.date().toLocalDateTime());
        leaveService.save(leave);
        return Result.success("请假申请已提交");
    }

    // 查询我的请假记录
    @GetMapping("/my")
    public Result<?> myLeaves(@RequestParam Long seniorId) {
        return Result.success(leaveService.query()
                .eq("senior_id", seniorId)
                .orderByDesc("create_time")
                .list());
    }
}