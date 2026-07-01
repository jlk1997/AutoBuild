package com.letfate.aidiviner.entity.database;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("clan_withdrawal_records")
public class ClanWithdrawalRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer clanLeaderId;
    private BigDecimal withdrawalAmount;
    private String alipayAccount;
    private String alipayRealName;
    private String status; // e.g., "SUCCESS", "FAILED", "PENDING"
    private String failureReason; // To store error message if status is FAILED
    private LocalDateTime createdAt;
}
