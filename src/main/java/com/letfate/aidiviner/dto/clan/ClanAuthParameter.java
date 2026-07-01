package com.letfate.aidiviner.dto.clan;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ClanAuthParameter {
    @NotEmpty(message = "认证码不能为空")
    private String authCode;
}
