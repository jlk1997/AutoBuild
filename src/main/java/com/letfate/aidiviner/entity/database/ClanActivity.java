package com.letfate.aidiviner.entity.database;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("clan_activities")
public class ClanActivity {
    @TableId(type = IdType.AUTO)
    private int id;

    @TableField("clan_leader_id")
    private int clanLeaderId;
    private String title;
    private String description;
    @TableField("activity_type")
    private String activityType;
    private BigDecimal price;
    @TableField("point_price")
    private int pointPrice;
    @TableField("max_participants")
    private Integer maxParticipants;

    @TableField(value = "current_participants", insertStrategy = FieldStrategy.NEVER)
    private int currentParticipants;

    @TableField("start_time")
    private LocalDateTime startTime;
    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("status")
    private String status;

    @TableField(value = "clan_revenue_rate", insertStrategy = FieldStrategy.NEVER)
    private BigDecimal clanRevenueRate;

    @TableField(value = "platform_fee_rate", insertStrategy = FieldStrategy.NEVER)
    private BigDecimal platformFeeRate;

    @TableField(value = "total_revenue", insertStrategy = FieldStrategy.NEVER)
    private BigDecimal totalRevenue;

    @TableField(value = "clan_revenue", insertStrategy = FieldStrategy.NEVER)
    private BigDecimal clanRevenue;

    @TableField(value = "platform_fee", insertStrategy = FieldStrategy.NEVER)
    private BigDecimal platformFee;

    @TableField(value = "created_time", insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(value = "updated_time", insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
    
    // 非数据库字段，用于前端显示用户参与状态
    @TableField(exist = false)
    private Boolean hasParticipated;
    
    // 非数据库字段，用于前端显示族长名称
    @TableField(exist = false)
    private String clanLeaderName;
    
    // 非数据库字段，用于前端判断是否为活动创建者
    @TableField(exist = false)
    private Boolean isOwner;
}
