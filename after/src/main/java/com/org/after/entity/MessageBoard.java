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
 * 留言反馈表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("message_board")
@ApiModel(value = "MessageBoard对象", description = "留言反馈表")
public class MessageBoard implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "message_id", type = IdType.AUTO)
    private Long messageId;

    @ApiModelProperty("留言用户ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty("标题")
    @TableField("title")
    private String title;

    @ApiModelProperty("内容")
    @TableField("content")
    private String content;

    @ApiModelProperty("类型 1:建议 2:投诉 3:报修")
    @TableField("type")
    private Integer type;

    @ApiModelProperty("留言时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty("回复内容")
    @TableField("reply_content")
    private String replyContent;

    @ApiModelProperty("回复时间")
    @TableField("reply_time")
    private LocalDateTime replyTime;

    @ApiModelProperty("回复人ID")
    @TableField("reply_user_id")
    private Long replyUserId;
}
