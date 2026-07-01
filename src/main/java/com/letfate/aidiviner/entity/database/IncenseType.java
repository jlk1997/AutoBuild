package com.letfate.aidiviner.entity.database;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("incense_type")
public class IncenseType {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String name;
    private String description;
    private Integer price;
    private Integer duration;
    
    @TableField("blessing_type")
    private String blessingType;
    
    @TableField("effect_description")
    private String effectDescription;
    
    @TableField("model_path")
    private String modelPath;
    
    private String color;
    
    @TableField("particle_effect")
    private String particleEffect;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
} 