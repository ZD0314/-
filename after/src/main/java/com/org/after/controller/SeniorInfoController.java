package com.org.after.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.Bed;
import com.org.after.entity.SeniorInfo;
import com.org.after.service.IBedService;
import com.org.after.service.ISeniorInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 老人档案表 前端控制器
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@RestController
// 【修改点1】路径改为 /senior，与前端 api 保持一致
@RequestMapping("/senior")
public class SeniorInfoController {

    @Autowired
    private ISeniorInfoService seniorInfoService;
    @Autowired
    private IBedService bedService;

    // 查询当前家属绑定的老人
    @GetMapping("/my")
    public Result<SeniorInfo> getMySenior(@RequestParam Long userId) {
        // 改用 list() 查询，避免 TooManyResultsException
        List<SeniorInfo> list = seniorInfoService.query().eq("family_user_id", userId).list();

        if (list == null || list.isEmpty()) {
            return Result.error("您尚未绑定任何老人，请联系管理员");
        }

        // 如果有多个，直接返回第一个
        return Result.success(list.get(0));
    }

    // 账户充值
    @PostMapping("/recharge")
    @Transactional
    public Result<?> recharge(@RequestBody Map<String, Object> params) {
        Long seniorId = Long.valueOf(params.get("seniorId").toString());
        // 处理金额，防止前端传数字或字符串
        java.math.BigDecimal amount = new java.math.BigDecimal(params.get("amount").toString());

        SeniorInfo senior = seniorInfoService.getById(seniorId);
        if (senior == null) return Result.error("老人不存在");

        // 1. 加余额
        senior.setAccountBalance(senior.getAccountBalance().add(amount));
        seniorInfoService.updateById(senior);

        // 2. (可选) 这里应该往 recharge_record 表插一条记录，为了简化暂略

        return Result.success("充值成功，当前余额：" + senior.getAccountBalance());
    }

    // 1. 分页查询 (合并了之前的两个方法，只保留这就一个，既能查全部也能带条件查)
    @GetMapping("/page")
    public Result<Page<SeniorInfo>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(defaultValue = "") String name,
                                         @RequestParam(required = false) String idCard) {
        LambdaQueryWrapper<SeniorInfo> wrapper = new LambdaQueryWrapper<>();
        if (!"".equals(name)) wrapper.like(SeniorInfo::getName, name);
        if (idCard != null && !"".equals(idCard)) wrapper.like(SeniorInfo::getIdCard, idCard);

        // 按 ID 倒序排列
        wrapper.orderByDesc(SeniorInfo::getSeniorId);

        return Result.success(seniorInfoService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 2. 列表查询 (给下拉框用)
    @GetMapping("/list")
    public Result<List<SeniorInfo>> list() {
        return Result.success(seniorInfoService.list());
    }

    // 3. 新增 (办理入住)
    @PostMapping
    public Result<?> save(@RequestBody SeniorInfo seniorInfo) {
        // 默认状态为 1 (在院)
        seniorInfo.setStatus(1);

        // 使用 LocalDate.now() 获取当前日期
        if (seniorInfo.getCheckinDate() == null) {
            seniorInfo.setCheckinDate(LocalDate.now());
        }

        seniorInfoService.save(seniorInfo);
        return Result.success();
    }

    // 4. 修改档案
    @PutMapping
    public Result<?> update(@RequestBody SeniorInfo seniorInfo) {
        seniorInfoService.updateById(seniorInfo);
        return Result.success();
    }

    // 5. 办理退住 (逻辑删除/归档)
    @PutMapping("/checkout/{id}")
    @Transactional
    public Result<?> checkout(@PathVariable Long id) {
        SeniorInfo senior = seniorInfoService.getById(id);
        if(senior == null) return Result.error("档案不存在");

        // A. 释放床位
        Bed bed = bedService.query().eq("senior_id", id).one();
        if (bed != null) {
            bed.setStatus(0); // 变空闲
            bed.setSeniorId(null); // 清空关联
            bedService.updateById(bed);
        }

        // B. 修改老人状态
        senior.setStatus(2); // 2: 已退住
        senior.setCheckoutDate(LocalDate.now());

        seniorInfoService.updateById(senior);

        return Result.success("退住办理成功，床位已释放");
    }

    // 6. 删除
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        seniorInfoService.removeById(id);
        return Result.success();
    }

    // 7. 快速变更状态 (用于护工登记外出/回院)
    @PutMapping("/status")
    public Result<?> changeStatus(@RequestBody SeniorInfo senior) {
        if (senior.getSeniorId() == null || senior.getStatus() == null) {
            return Result.error("参数错误");
        }

        // 只更新状态字段，不影响其他信息
        SeniorInfo updateEntity = new SeniorInfo();
        updateEntity.setSeniorId(senior.getSeniorId());
        updateEntity.setStatus(senior.getStatus());

        seniorInfoService.updateById(updateEntity);
        return Result.success("状态变更成功");
    }
}