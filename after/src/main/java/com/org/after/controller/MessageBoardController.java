package com.org.after.controller;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.MessageBoard;
import com.org.after.service.IMessageBoardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/message")
public class MessageBoardController {

    @Autowired
    private IMessageBoardService messageBoardService;

    // 1. 分页查询 (是否回复筛选)
    @GetMapping("/page")
    public Result<Page<MessageBoard>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @RequestParam(required = false) Integer type) {
        LambdaQueryWrapper<MessageBoard> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(MessageBoard::getType, type);
        }
        // 未回复的排在前面 (reply_content 为空)
        wrapper.orderByAsc(MessageBoard::getReplyTime).orderByDesc(MessageBoard::getCreateTime);
        return Result.success(messageBoardService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 2. 提交留言 (家属用)
    @PostMapping
    public Result<?> save(@RequestBody MessageBoard message) {
        message.setCreateTime(DateUtil.date().toLocalDateTime());
        messageBoardService.save(message);
        return Result.success("留言提交成功");
    }

    // 3. 回复留言 (护工用)
    @PutMapping("/reply")
    public Result<?> reply(@RequestBody MessageBoard message) {
        // 必须传 messageId 和 replyContent
        if (message.getMessageId() == null || message.getReplyContent() == null) {
            return Result.error("参数错误");
        }
        message.setReplyTime(DateUtil.date().toLocalDateTime());
        // 实际开发中这里应该 setReplyUserId(currentUser.getId())
        messageBoardService.updateById(message);
        return Result.success("回复成功");
    }

    // 4. 删除
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        messageBoardService.removeById(id);
        return Result.success();
    }
}