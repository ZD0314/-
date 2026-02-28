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
 * 系统公告表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("notice")
@ApiModel(value = "Notice对象", description = "系统公告表")
public class Notice implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "notice_id", type = IdType.AUTO)
    private Long noticeId;

    @ApiModelProperty("标题")
    @TableField("title")
    private String title;

    @ApiModelProperty("内容(富文本)")
    @TableField("content")
    private String content;

    @ApiModelProperty("类型 1:通知 2:政策 3:养生知识")
    @TableField("type")
    private Integer type;

    @ApiModelProperty("状态 1:发布 0:撤回")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("发布人")
    @TableField("create_by")
    private String createBy;

    @ApiModelProperty("发布时间")
    @TableField("create_time")
    private LocalDateTime createTime;
}
