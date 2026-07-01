package com.letfate.aidiviner.dto.tool.constellation;

import lombok.Data;
import com.letfate.aidiviner.entity.database.ToolConstellation;

@Data
public class ConstellationResponse {
    private ToolConstellation constellationInfo;
    private String analysis;
    private String dailyHoroscope;
    private String weeklyHoroscope;
    private String monthlyHoroscope;
    
    public ConstellationResponse(ToolConstellation constellation, String analysis, 
                               String daily, String weekly, String monthly) {
        this.constellationInfo = constellation;
        this.analysis = analysis;
        this.dailyHoroscope = daily;
        this.weeklyHoroscope = weekly;
        this.monthlyHoroscope = monthly;
    }
} 