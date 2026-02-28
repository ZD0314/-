package com.org.after.service;

import com.org.after.entity.Bill;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 月度账单表 服务类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
public interface IBillService extends IService<Bill> {

    // 定义两个核心业务方法
    void generateBills(String month);
    void payBill(Long billId);

}
