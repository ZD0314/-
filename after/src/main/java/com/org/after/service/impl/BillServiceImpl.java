package com.org.after.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.org.after.entity.*;
import com.org.after.mapper.*;
import com.org.after.service.IBillService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 月度账单表 服务实现类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Service
public class BillServiceImpl extends ServiceImpl<BillMapper, Bill> implements IBillService {
    @Autowired
    private SeniorInfoMapper seniorMapper;
    @Autowired
    private BedMapper bedMapper;
    @Autowired
    private RoomMapper roomMapper;
    @Autowired
    private RoomTypeMapper roomTypeMapper;
    @Autowired
    private FeeStandardMapper feeStandardMapper;

    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务
    public void generateBills(String month) {
        // 1. 防重校验：如果该月已经生成过，抛出异常
        Long count = this.query().eq("bill_month", month).count();
        if (count > 0) {
            throw new RuntimeException("【" + month + "】月的账单已生成，请勿重复操作！");
        }

        // 2. 获取所有“在院”的老人 (状态为1)
        List<SeniorInfo> seniors = seniorMapper.selectList(new QueryWrapper<SeniorInfo>().eq("status", 1));
        if (seniors.isEmpty()) {
            throw new RuntimeException("当前没有在院老人，无法生成账单");
        }

        // 3. 预加载所有收费标准 (转成 Map 方便取值：Key=费用名, Value=金额)
        // 假设 fee_standard 表里有 '标准餐费', '一级护理', '二级护理' 等名称
        List<FeeStandard> fees = feeStandardMapper.selectList(null);
        Map<String, BigDecimal> feeMap = fees.stream()
                .collect(Collectors.toMap(FeeStandard::getFeeName, FeeStandard::getAmount));

        // 4. 遍历每个老人，计算费用
        for (SeniorInfo senior : seniors) {
            BigDecimal totalAmount = BigDecimal.ZERO;
            JSONObject detail = JSONUtil.createObj(); // 用于存明细 JSON

            // --- A. 计算床位费 ---
            BigDecimal bedPrice = BigDecimal.ZERO;
            // 查床位 -> 查房间 -> 查类型 -> 拿价格
            Bed bed = bedMapper.selectOne(new QueryWrapper<Bed>().eq("senior_id", senior.getSeniorId()));
            if (bed != null) {
                Room room = roomMapper.selectById(bed.getRoomId());
                if (room != null) {
                    RoomType type = roomTypeMapper.selectById(room.getTypeId());
                    if (type != null) {
                        bedPrice = type.getPrice();
                    }
                }
            }
            totalAmount = totalAmount.add(bedPrice);
            detail.set("床位费", bedPrice);

            // --- B. 计算护理费 ---
            // 根据老人的 care_level (如 '一级护理') 去收费标准里找
            String careLevel = senior.getCareLevel();
            // 尝试匹配 "一级护理费"，如果没找到则默认 0
            BigDecimal carePrice = feeMap.getOrDefault(careLevel + "费",
                    feeMap.getOrDefault(careLevel, BigDecimal.ZERO));

            totalAmount = totalAmount.add(carePrice);
            detail.set("护理费(" + careLevel + ")", carePrice);

            // --- C. 计算餐费 (固定项) ---
            BigDecimal foodPrice = feeMap.getOrDefault("标准餐费", new BigDecimal("800")); // 默认800
            totalAmount = totalAmount.add(foodPrice);
            detail.set("餐费", foodPrice);

            // --- D. 生成账单对象 ---
            Bill bill = new Bill();
            bill.setSeniorId(senior.getSeniorId());
            bill.setBillMonth(month);
            bill.setTotalAmount(totalAmount);
            bill.setStatus(0); // 0:未支付
            bill.setCreateTime(DateUtil.date().toLocalDateTime()); // 记录当前时间
            bill.setDetailJson(detail.toString()); // 存入 JSON 字符串

            this.save(bill);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务，保证扣款和改状态同时成功
    public void payBill(Long billId) {
        // 1. 查询账单
        Bill bill = this.getById(billId);
        if (bill == null) {
            throw new RuntimeException("账单不存在");
        }
        if (bill.getStatus() == 1) {
            throw new RuntimeException("该账单已支付，请勿重复操作");
        }

        // 2. 查询老人信息
        SeniorInfo senior = seniorMapper.selectById(bill.getSeniorId());
        if (senior == null) {
            throw new RuntimeException("关联的老人档案不存在");
        }

        // 3. 【核心逻辑】检查余额是否充足
        // senior.getAccountBalance() < bill.getTotalAmount()
        if (senior.getAccountBalance().compareTo(bill.getTotalAmount()) < 0) {
            throw new RuntimeException("账户余额不足，支付失败！当前余额：" + senior.getAccountBalance() + "元");
        }

        // 4. 【核心逻辑】扣除余额
        BigDecimal newBalance = senior.getAccountBalance().subtract(bill.getTotalAmount());
        senior.setAccountBalance(newBalance);
        seniorMapper.updateById(senior);

        // 5. 更新账单状态
        bill.setStatus(1); // 标记已支付
        bill.setPayTime(DateUtil.date().toLocalDateTime());
        this.updateById(bill);
    }
}
