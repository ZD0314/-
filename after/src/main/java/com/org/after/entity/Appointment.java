package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 预约申请表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("appointment")
@ApiModel(value = "Appointment对象", description = "预约申请表")
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "appoint_id", type = IdType.AUTO)
    private Long appointId;

    @ApiModelProperty("申请人ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty("类型 1:参观 2:入住申请")
    @TableField("type")
    private Integer type;

    @ApiModelProperty("联系人姓名")
    @TableField("contact_name")
    private String contactName;

    @ApiModelProperty("联系电话")
    @TableField("contact_phone")
    private String contactPhone;

    @ApiModelProperty("预约日期")
    @TableField("appoint_date")
    private LocalDate appointDate;

    @ApiModelProperty("备注/需求")
    @TableField("note")
    private String note;

    @ApiModelProperty("状态 0:待处理 1:已同意 2:已拒绝 3:已完成")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("处理时间")
    @TableField("handle_time")
    private LocalDateTime handleTime;

    @ApiModelProperty("处理人ID")
    @TableField("handler_id")
    private Long handlerId;

    @ApiModelProperty("提交时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}
