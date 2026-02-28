package com.org.after.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.Bed;
import com.org.after.entity.Room;
import com.org.after.service.IBedService;
import com.org.after.service.IRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 房间信息表 前端控制器
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@RestController
@RequestMapping("/room")
public class RoomController {
    @Autowired
    private IRoomService roomService;
    @Autowired
    private IBedService bedService;

    // 分页查询 (带房间号搜索)
    @GetMapping("/page")
    public Result<Page<Room>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(defaultValue = "") String roomNumber) {
        LambdaQueryWrapper<Room> wrapper = Wrappers.lambdaQuery();
        if (!"".equals(roomNumber)) {
            wrapper.like(Room::getRoomNumber, roomNumber);
        }
        wrapper.orderByAsc(Room::getRoomNumber);
        return Result.success(roomService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 查询所有房间（给床位管理页面的下拉框用）
    @GetMapping("/list")
    public Result<List<Room>> list() {
        return Result.success(roomService.list());
    }

    @PostMapping
    public Result<?> save(@RequestBody Room room) {
        roomService.save(room);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Room room) {
        roomService.updateById(room);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roomService.removeById(id);
        return Result.success();
    }

    @GetMapping("/monitor")
    public Result<String> getMonitorUrl(@RequestParam Long seniorId) {
        // 1. 根据老人ID查床位
        Bed bed = bedService.query().eq("senior_id", seniorId).one();
        if (bed == null) {
            return Result.error("该老人未分配床位");
        }

        // 2. 根据床位关联的房间ID查房间
        Room room = roomService.getById(bed.getRoomId());
        if (room == null || room.getMonitorUrl() == null) {
            return Result.error("该房间未配置监控地址");
        }

        return Result.success(room.getMonitorUrl());
    }


}
