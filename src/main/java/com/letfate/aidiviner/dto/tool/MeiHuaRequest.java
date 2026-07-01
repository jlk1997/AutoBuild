package com.letfate.aidiviner.dto.tool;

import lombok.Data;

@Data
public class MeiHuaRequest {
    private String question;
    private String birthDate;
    private String birthTime;
    private String divinationTime;
} 