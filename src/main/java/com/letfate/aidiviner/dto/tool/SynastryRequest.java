package com.letfate.aidiviner.dto.tool;

import lombok.Data;

@Data
public class SynastryRequest {
    private String person1BirthDate;
    private String person1BirthTime;
    private String person1Name;
    private String person2BirthDate;
    private String person2BirthTime;
    private String person2Name;
} 