package com.letfate.aidiviner.dto.incense;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class IncenseResponse {
    private Integer recordId;
    private String incenseName;
    private String blessingMessage;
    private Integer duration;
    private String color;
    private String particleEffect;
    private String modelPath;
    private LocalDateTime blessingStartTime;
    private LocalDateTime blessingEndTime;
    private String status;
} 