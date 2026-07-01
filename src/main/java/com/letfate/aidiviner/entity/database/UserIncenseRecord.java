package com.letfate.aidiviner.entity.database;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_incense_record")
public class UserIncenseRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    @TableField("user_phone")
    private String userPhone;
    
    @TableField("incense_type_id")
    private Integer incenseTypeId;
    
    @TableField("wish_content")
    private String wishContent;
    
    @TableField("related_divination_id")
    private Integer relatedDivinationId;
    
    private Integer cost;
    private String status; // active, expired
    
    @TableField("blessing_start_time")
    private LocalDateTime blessingStartTime;
    
    @TableField("blessing_end_time")
    private LocalDateTime blessingEndTime;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
} 