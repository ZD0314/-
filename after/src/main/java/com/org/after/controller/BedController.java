package com.org.after.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.Bed;
import com.org.after.service.IBedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 床位表 前端控制器
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@RestController
@RequestMapping("/bed")
public class BedController {
    @Autowired
    private IBedService bedService;

    // 分页查询
    @GetMapping("/page")
    public Result<Page<Bed>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        // 这里的查询比较简单，如果想显示老人名字，需要在前端做关联查询，或者后端写 XML 联表
        // 为了降低难度，这里只查单表，前端根据 status 显示状态即可
        LambdaQueryWrapper<Bed> wrapper = Wrappers.lambdaQuery();
        wrapper.orderByAsc(Bed::getBedNumber);
        return Result.success(bedService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    @PostMapping
    public Result<?> save(@RequestBody Bed bed) {
        // 默认状态为空闲
        bed.setStatus(0);
        bedService.save(bed);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Bed bed) {
        bedService.updateById(bed);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        bedService.removeById(id);
        return Result.success();
    }
}
