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

/**
 * <p>
 * 系统日志表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("sys_log")
@ApiModel(value = "Log对象", description = "系统日志表")
public class Log implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;

    @ApiModelProperty("操作用户ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty("操作账号")
    @TableField("username")
    private String username;

    @ApiModelProperty("操作类型")
    @TableField("operation")
    private String operation;

    @ApiModelProperty("请求方法")
    @TableField("method")
    private String method;

    @ApiModelProperty("请求参数")
    @TableField("params")
    private String params;

    @ApiModelProperty("IP地址")
    @TableField("ip")
    private String ip;

    @ApiModelProperty("操作时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}
