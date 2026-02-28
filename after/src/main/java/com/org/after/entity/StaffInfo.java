package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 员工详细信息表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("staff_info")
@ApiModel(value = "StaffInfo对象", description = "员工详细信息表")
public class StaffInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "staff_id", type = IdType.AUTO)
    private Long staffId;

    @ApiModelProperty("关联sys_user的ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty("所属部门ID")
    @TableField("dept_id")
    private Long deptId;

    @ApiModelProperty("职位")
    @TableField("position")
    private String position;

    @ApiModelProperty("入职日期")
    @TableField("entry_date")
    private LocalDate entryDate;

    @ApiModelProperty("性别 0:女 1:男")
    @TableField("gender")
    private Integer gender;
}
