package com.letfate.aidiviner.dto.tool.constellation;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConstellationParameter {
    @NotEmpty(message="星座名称不能为空")
    private String constellation;
    
    @NotEmpty(message="占卜问题不能为空") 
    private String question;
    
    @NotNull(message="出生年份不能为空")
    private Integer birthYear;
    
    @NotNull(message="出生月份不能为空")
    private Integer birthMonth;
    
    @NotNull(message="出生日期不能为空")
    private Integer birthDay;
} 