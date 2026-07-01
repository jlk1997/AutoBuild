package com.letfate.aidiviner.dto.clan;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BindAlipayParameter {
    
    @NotBlank(message = "Alipay account cannot be blank")
    private String alipayAccount;
    
    @NotBlank(message = "Real name cannot be blank")
    private String realName;
}
