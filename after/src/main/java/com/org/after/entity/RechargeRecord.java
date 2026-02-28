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
 * 充值记录表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("recharge_record")
@ApiModel(value = "RechargeRecord对象", description = "充值记录表")
public class RechargeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    @ApiModelProperty("充值对象")
    @TableField("senior_id")
    private Long seniorId;

    @ApiModelProperty("充值金额")
    @TableField("amount")
    private BigDecimal amount;

    @ApiModelProperty("方式 1:支付宝 2:微信 3:银行卡")
    @TableField("pay_method")
    private Integer payMethod;

    @ApiModelProperty("充值时间")
    @TableField("recharge_time")
    private LocalDateTime rechargeTime;

    @ApiModelProperty("操作人(家属)")
    @TableField("operate_user_id")
    private Long operateUserId;
}
