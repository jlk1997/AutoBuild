package com.letfate.aidiviner.entity.database;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("clan_revenue_records")
public class ClanRevenueRecord {
    @TableId(type = IdType.AUTO)
    private int id;

    private int clanLeaderId;
    private int activityId;
    private int participationId;
    private BigDecimal revenueAmount;
    private BigDecimal platformCommission;
    private BigDecimal originalAmount;

    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
