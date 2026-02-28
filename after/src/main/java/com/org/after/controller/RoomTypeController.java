package com.org.after.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.RoomType;
import com.org.after.service.IRoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 房间类型表 前端控制器
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@RestController
@RequestMapping("/roomType")
public class RoomTypeController {
    @Autowired
    private IRoomTypeService roomTypeService;

    // 分页查询
    @GetMapping("/page")
    public Result<Page<RoomType>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(roomTypeService.page(new Page<>(pageNum, pageSize)));
    }

    // 查询所有类型（给房间管理页面的下拉框用）
    @GetMapping("/list")
    public Result<List<RoomType>> list() {
        return Result.success(roomTypeService.list());
    }

    // 新增
    @PostMapping
    public Result<?> save(@RequestBody RoomType roomType) {
        roomTypeService.save(roomType);
        return Result.success();
    }

    // 修改
    @PutMapping
    public Result<?> update(@RequestBody RoomType roomType) {
        roomTypeService.updateById(roomType);
        return Result.success();
    }

    // 删除
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roomTypeService.removeById(id);
        return Result.success();
    }
}
