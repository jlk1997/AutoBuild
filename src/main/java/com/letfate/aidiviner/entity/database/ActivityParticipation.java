package com.letfate.aidiviner.entity.database;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("activity_participations")
public class ActivityParticipation {
    @TableId(type = IdType.AUTO)
    private int id;

    private int activityId;
    private int userId;
    private String orderId;
    private BigDecimal paymentAmount;
    private String paymentMethod;

    @TableField(insertStrategy = FieldStrategy.NEVER)
    private String paymentStatus;

    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime paymentTime;

    private String alipayTradeNo;
    private String certificateUrl;
    private String blessingContent;

    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
