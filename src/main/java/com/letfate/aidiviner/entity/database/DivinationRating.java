package com.letfate.aidiviner.entity.database;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("divination_rating")
public class DivinationRating {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer recordId;
    private Integer ratingScore; // 1-10分
    private String negativeAspects;
    private String suggestedIncenseTypes;
    private LocalDateTime createdAt;
} 