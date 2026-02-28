package com.org.after.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.Notice;
import com.org.after.service.INoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private INoticeService noticeService;

    // 分页查询公告 (前台用)
    @GetMapping("/page")
    public Result<Page<Notice>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                     @RequestParam(defaultValue = "") String title) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        // 只查发布状态的 (status=1)
        wrapper.eq(Notice::getStatus, 1);
        if (!"".equals(title)) {
            wrapper.like(Notice::getTitle, title);
        }
        wrapper.orderByDesc(Notice::getCreateTime);
        return Result.success(noticeService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 发布公告
    @PostMapping
    public Result<?> save(@RequestBody Notice notice) {
        notice.setCreateTime(LocalDateTime.now());
        notice.setStatus(1); // 默认发布
        noticeService.save(notice);
        return Result.success();
    }

    // 修改
    @PutMapping
    public Result<?> update(@RequestBody Notice notice) {
        noticeService.updateById(notice);
        return Result.success();
    }

    // 删除
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }
}