package com.org.after.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.FeeStandard;
import com.org.after.service.IFeeStandardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fee-standard")
public class FeeStandardController {
    @Autowired private IFeeStandardService feeService;

    @GetMapping("/page")
    public Result<Page<FeeStandard>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(feeService.page(new Page<>(pageNum, pageSize)));
    }

    @PostMapping
    public Result<?> save(@RequestBody FeeStandard fee) {
        feeService.save(fee);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody FeeStandard fee) {
        feeService.updateById(fee);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        feeService.removeById(id);
        return Result.success();
    }
}