package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * <p>
 * 外出请假表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("leave_application")
@ApiModel(value = "LeaveApplication对象", description = "外出请假表")
public class LeaveApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "leave_id", type = IdType.AUTO)
    private Long leaveId;

    @ApiModelProperty("关联老人")
    @TableField("senior_id")
    private Long seniorId;

    @ApiModelProperty("开始时间")
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @ApiModelProperty("预计返回时间")
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    @ApiModelProperty("外出原因")
    @TableField("reason")
    private String reason;

    @ApiModelProperty("状态 0:待审批 1:审批通过 2:驳回 3:已销假")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("申请人(家属)ID")
    @TableField("apply_user_id")
    private Long applyUserId;

    @ApiModelProperty("审批人ID")
    @TableField("audit_user_id")
    private Long auditUserId;

    // 【2】手动添加下面这个字段
    @ApiModelProperty("申请时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}
