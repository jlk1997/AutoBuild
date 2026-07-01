package com.letfate.aidiviner.dto.tool;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class TarotResult {
    private List<Map<String, Object>> cards;
    private String interpretation;
    private String advice;
} 