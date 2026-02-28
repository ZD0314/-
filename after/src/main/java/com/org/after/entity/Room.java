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
 * 房间信息表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("room")
@ApiModel(value = "Room对象", description = "房间信息表")
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "room_id", type = IdType.AUTO)
    private Long roomId;

    @ApiModelProperty("房间号")
    @TableField("room_number")
    private String roomNumber;

    @ApiModelProperty("关联房间类型")
    @TableField("type_id")
    private Long typeId;

    @ApiModelProperty("楼层")
    @TableField("floor")
    private Integer floor;

    @ApiModelProperty("房间状态 1:正常 0:维修中")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("监控地址")
    @TableField("monitor_url")
    private String monitorUrl;
}
