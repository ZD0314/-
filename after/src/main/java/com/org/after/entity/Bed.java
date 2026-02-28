package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 床位表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("bed")
@ApiModel(value = "Bed对象", description = "床位表")
public class Bed implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "bed_id", type = IdType.AUTO)
    private Long bedId;

    @ApiModelProperty("所属房间")
    @TableField("room_id")
    private Long roomId;

    @ApiModelProperty("床位号")
    @TableField("bed_number")
    private String bedNumber;

    @ApiModelProperty("状态 0:空闲 1:占用 2:维修")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("当前入住老人ID (为空则未占用)")
    @TableField("senior_id")
    private Long seniorId;
}
