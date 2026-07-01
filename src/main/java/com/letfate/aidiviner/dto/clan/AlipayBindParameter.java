package com.letfate.aidiviner.dto.clan;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AlipayBindParameter {
    @NotEmpty(message = "支付宝账号不能为空")
    private String alipayAccount;
    
    @NotEmpty(message = "支付宝实名不能为空")
    private String alipayRealName;
}
