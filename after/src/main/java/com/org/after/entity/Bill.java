package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 月度账单表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("bill")
@ApiModel(value = "Bill对象", description = "月度账单表")
public class Bill implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "bill_id", type = IdType.AUTO)
    private Long billId;

    @ApiModelProperty("关联老人")
    @TableField("senior_id")
    private Long seniorId;

    @ApiModelProperty("账单月份(如 2023-10)")
    @TableField("bill_month")
    private String billMonth;

    @ApiModelProperty("总金额")
    @TableField("total_amount")
    private BigDecimal totalAmount;

    @ApiModelProperty("费用明细JSON(床位费:1000, 护理费:500)")
    @TableField("detail_json")
    private String detailJson;

    @ApiModelProperty("状态 0:未支付 1:已支付 2:已取消")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("生成时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty("支付时间")
    @TableField("pay_time")
    private LocalDateTime payTime;
}
