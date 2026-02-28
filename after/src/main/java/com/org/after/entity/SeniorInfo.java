package com.org.after.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 老人档案表
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Getter
@Setter
@TableName("senior_info")
@ApiModel(value = "SeniorInfo对象", description = "老人档案表")
public class SeniorInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "senior_id", type = IdType.AUTO)
    private Long seniorId;

    @ApiModelProperty("老人姓名")
    @TableField("name")
    private String name;

    @ApiModelProperty("性别 0:女 1:男")
    @TableField("gender")
    private Integer gender;

    @ApiModelProperty("年龄")
    @TableField("age")
    private Integer age;

    @ApiModelProperty("身份证号")
    @TableField("id_card")
    private String idCard;

    @ApiModelProperty("老人联系电话(可选)")
    @TableField("phone")
    private String phone;

    @ApiModelProperty("照片")
    @TableField("photo")
    private String photo;

    @ApiModelProperty("护理等级 (自理, 半自理, 全护理)")
    @TableField("care_level")
    private String careLevel;

    @ApiModelProperty("入住日期")
    @TableField("checkin_date")
    private LocalDate checkinDate;

    @ApiModelProperty("退住/归档日期")
    @TableField("checkout_date")
    private LocalDate checkoutDate;

    @ApiModelProperty("健康备注/病史")
    @TableField("health_notes")
    private String healthNotes;

    @ApiModelProperty("账户余额")
    @TableField("account_balance")
    private BigDecimal accountBalance;

    @ApiModelProperty("状态 0:预约中 1:在院 2:已退住(归档) 3:外出")
    @TableField("status")
    private Integer status;

    @ApiModelProperty("关联家属账号ID(sys_user)")
    @TableField("family_user_id")
    private Long familyUserId;

    @ApiModelProperty("紧急联系人姓名")
    @TableField("emergency_contact")
    private String emergencyContact;

    @ApiModelProperty("紧急联系人电话")
    @TableField("emergency_phone")
    private String emergencyPhone;
}
