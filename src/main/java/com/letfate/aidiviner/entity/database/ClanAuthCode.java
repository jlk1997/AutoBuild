package com.letfate.aidiviner.entity.database;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("clan_auth_codes")
public class ClanAuthCode {
    @TableId(type = IdType.AUTO)
    private int id;

    @TableField("auth_code")
    private String authCode;
    
    @TableField("clan_name")
    private String clanName;

    @TableField("is_used")
    private boolean used;

    @TableField("used_by_user_id")
    private Integer usedByUserId;

    @TableField("used_time")
    private LocalDateTime usedTime;

    @TableField("created_time")
    private LocalDateTime createdTime;
}