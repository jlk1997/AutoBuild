package com.letfate.aidiviner.dto.incense;

import lombok.Data;

@Data
public class IncenseRequest {
    private Integer incenseTypeId;
    private String wishContent;
    private Integer relatedDivinationId; // 可选，关联的算命记录ID
} 