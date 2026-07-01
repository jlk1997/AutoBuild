package com.letfate.aidiviner.dto.clan;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateActivityParameter {
    @NotEmpty(message = "活动标题不能为空")
    private String title;
    
    @NotEmpty(message = "活动描述不能为空")  
    private String description;
    
    private String activityType = "zhongyuanjie";
    
    @NotNull(message = "参与费用不能为空")
    @DecimalMin(value = "0.01", message = "参与费用必须大于0")
    private BigDecimal price;
    
    private Integer maxParticipants;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
}
