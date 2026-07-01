package com.letfate.aidiviner.dto.tool;

import lombok.Data;
import java.util.List;

@Data
public class LiuYaoResult {
    private String hexagram;
    private List<Integer> changingLines;
    private String interpretation;
    private String advice;
} 