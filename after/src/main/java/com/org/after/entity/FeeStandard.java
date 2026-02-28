package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 收费标准配置表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("fee_standard")
@ApiModel(value = "FeeStandard对象", description = "收费标准配置表")
public class FeeStandard implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "fee_id", type = IdType.AUTO)
    private Long feeId;

    @ApiModelProperty("费用名称(护理费/餐费等)")
    @TableField("fee_name")
    private String feeName;

    @ApiModelProperty("金额")
    @TableField("amount")
    private BigDecimal amount;

    @ApiModelProperty("单位(月/次/天)")
    @TableField("unit")
    private String unit;

    @ApiModelProperty("是否启用")
    @TableField("is_active")
    private Integer isActive;
}
