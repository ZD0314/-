package com.org.after.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.org.after.common.Result;
import com.org.after.entity.HealthData;
import com.org.after.service.IHealthDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/health")
public class HealthDataController {

    @Autowired
    private IHealthDataService healthDataService;

    // 分页查询 (支持按老人ID或护工ID查)
    @GetMapping("/page")
    public Result<Page<HealthData>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) Long seniorId) {
        LambdaQueryWrapper<HealthData> wrapper = new LambdaQueryWrapper<>();
        if (seniorId != null) {
            wrapper.eq(HealthData::getSeniorId, seniorId);
        }
        wrapper.orderByDesc(HealthData::getMeasureTime);
        return Result.success(healthDataService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    // 录入数据
    @PostMapping
    public Result<?> save(@RequestBody HealthData healthData) {
        if(healthData.getMeasureTime() == null) {
            healthData.setMeasureTime(DateUtil.date().toLocalDateTime());
        }
        healthDataService.save(healthData);
        return Result.success();
    }

    // 删除
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        healthDataService.removeById(id);
        return Result.success();
    }

    // 【新增】查询某位老人的所有历史数据（用于画图）
    @GetMapping("/history")
    public Result<?> getHistory(@RequestParam Long seniorId) {
        return Result.success(healthDataService.query()
                .eq("senior_id", seniorId)
                .orderByAsc("measure_time") // 按时间正序，方便画图
                .list());
    }

    /**
     * 导出所有健康数据到 Excel
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws Exception {
        // 1. 查询所有数据
        List<HealthData> list = healthDataService.list();

        // 2. 创建 Writer
        ExcelWriter writer = ExcelUtil.getWriter(true);

        // 3. 自定义标题别名 (可选，让表头显示中文)
        writer.addHeaderAlias("measureTime", "测量时间");
        writer.addHeaderAlias("seniorId", "老人ID");
        writer.addHeaderAlias("temperature", "体温");
        writer.addHeaderAlias("bloodPressure", "血压");
        writer.addHeaderAlias("bloodSugar", "血糖");
        writer.addHeaderAlias("heartRate", "心率");

        // 4. 写出数据
        writer.write(list, true);

        // 5. 设置浏览器响应格式
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = java.net.URLEncoder.encode("健康数据报表", "UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        // 6. 输出流
        ServletOutputStream out = response.getOutputStream();
        writer.flush(out, true);
        writer.close();
        out.close();
    }
}