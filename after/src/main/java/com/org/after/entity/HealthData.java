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
 * 健康体征数据表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("health_data")
@ApiModel(value = "HealthData对象", description = "健康体征数据表")
public class HealthData implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "data_id", type = IdType.AUTO)
    private Long dataId;

    @ApiModelProperty("关联老人")
    @TableField("senior_id")
    private Long seniorId;

    @ApiModelProperty("体温")
    @TableField("temperature")
    private BigDecimal temperature;

    @ApiModelProperty("血压(如 120/80)")
    @TableField("blood_pressure")
    private String bloodPressure;

    @ApiModelProperty("心率")
    @TableField("heart_rate")
    private Integer heartRate;

    @ApiModelProperty("血糖")
    @TableField("blood_sugar")
    private BigDecimal bloodSugar;

    @ApiModelProperty("测量时间")
    @TableField("measure_time")
    private LocalDateTime measureTime;

    @ApiModelProperty("记录人(护工)ID")
    @TableField("recorder_id")
    private Long recorderId;
}
