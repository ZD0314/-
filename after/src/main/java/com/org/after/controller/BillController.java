package com.org.after.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.Bill;
import com.org.after.service.IBillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 月度账单表 前端控制器
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@RestController
@RequestMapping("/bill")
public class BillController {
    @Autowired
    private IBillService billService;

    // 1. 分页查询账单
    @GetMapping("/page")
    public Result<Page<Bill>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(defaultValue = "") String billMonth,
                                   @RequestParam(required = false) Long seniorId) {

        LambdaQueryWrapper<Bill> wrapper = Wrappers.lambdaQuery();
        // 如果传了月份
        if (!"".equals(billMonth)) {
            wrapper.eq(Bill::getBillMonth, billMonth);
        }
        // 如果传了老人ID (用于查某个人的账单)
        if (seniorId != null) {
            wrapper.eq(Bill::getSeniorId, seniorId);
        }

        wrapper.orderByDesc(Bill::getBillMonth).orderByDesc(Bill::getStatus); // 按月份倒序，未支付在前

        return Result.success(billService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 2. 一键生成账单
    @PostMapping("/generate")
    public Result<?> generate(@RequestParam String month) {
        try {
            billService.generateBills(month);
            return Result.success("生成成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 3. 模拟支付
    @PutMapping("/pay/{id}")
    public Result<?> pay(@PathVariable Long id) {
        try {
            billService.payBill(id);
            return Result.success("支付成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }


    // 4. 删除账单 (仅限未支付的)
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Bill bill = billService.getById(id);
        if(bill.getStatus() == 1) {
            return Result.error("已支付的账单无法删除（已归档）");
        }
        billService.removeById(id);
        return Result.success();
    }
}
