package com.letfate.aidiviner.entity.database;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
public class User {
    @TableId(type=IdType.AUTO)
    private int id;

    @TableField("phone_number")
    private String phoneNumber;
    private String password;

    @TableField("reward_balance")
    private int rewardBalance;

    @TableField("recharge_balance")
    private int rechargeBalance;

    @TableField("check_in")
    private boolean checkIn;

    @TableField("group_id")
    private int groupId;

    @TableField("group_expiration_time")
    private LocalDateTime groupExpirationTime;

    // 族长相关字段
    @TableField("user_type")
    private String userType; // normal, clan_leader

    @TableField("clan_auth_code_id")
    private Integer clanAuthCodeId;
    
    @TableField("clan_name")
    private String clanName;
    
    @TableField("clan_certified_at")
    private LocalDateTime clanCertifiedAt;

    @TableField("clan_revenue_balance")
    private BigDecimal clanRevenueBalance;

    @TableField("alipay_account")
    private String alipayAccount;
    
    @TableField("alipay_real_name")
    private String alipayRealName;
}