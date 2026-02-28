package com.org.after.controller;

import com.org.after.common.Result;
import com.org.after.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired private IBedService bedService;
    @Autowired private ISeniorInfoService seniorService;
    @Autowired private IBillService billService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardData() {
        Map<String, Object> map = new HashMap<>();

        // 1. 床位统计
        long totalBeds = bedService.count();
        long activeBeds = bedService.query().eq("status", 1).count(); // 状态1为占用
        map.put("totalBeds", totalBeds);
        map.put("activeBeds", activeBeds);
        // 入住率
        map.put("occupancyRate", totalBeds == 0 ? 0 : (activeBeds * 100 / totalBeds));

        // 2. 老人统计
        long totalSeniors = seniorService.query().eq("status", 1).count(); // 在院老人
        map.put("totalSeniors", totalSeniors);

        // 3. 营收统计 (统计所有已支付账单的总金额)
        // 注意：这里需要自己写 Mapper XML 或者用 stream 处理，这里简化用 MybatisPlus 查出来求和
        // 实际项目中建议写 SQL: select sum(total_amount) from bill where status = 1
        BigDecimal totalIncome = billService.list().stream()
                .filter(b -> b.getStatus() == 1) // 已支付
                .map(b -> b.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        map.put("totalIncome", totalIncome);

        return Result.success(map);
    }
}