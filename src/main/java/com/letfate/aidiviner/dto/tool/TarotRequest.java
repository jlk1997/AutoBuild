package com.letfate.aidiviner.dto.tool;

import lombok.Data;

@Data
public class TarotRequest {
    private String question;
    private String spreadType;
    private String birthDate;
} 