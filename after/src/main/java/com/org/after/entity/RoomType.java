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
 * 房间类型表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("room_type")
@ApiModel(value = "RoomType对象", description = "房间类型表")
public class RoomType implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "type_id", type = IdType.AUTO)
    private Long typeId;

    @ApiModelProperty("类型名称(如:单人间, 双人间)")
    @TableField("type_name")
    private String typeName;

    @ApiModelProperty("床位费/月")
    @TableField("price")
    private BigDecimal price;

    @ApiModelProperty("介绍")
    @TableField("description")
    private String description;

    @ApiModelProperty("展示图片")
    @TableField("cover_img")
    private String coverImg;

    @ApiModelProperty("配套设施(电视,空调等)")
    @TableField("facilities")
    private String facilities;
}
