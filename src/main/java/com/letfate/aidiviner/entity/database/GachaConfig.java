package com.letfate.aidiviner.entity.database;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("gacha_config")
public class GachaConfig {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer rewardAmount;
    private BigDecimal probability;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
} 