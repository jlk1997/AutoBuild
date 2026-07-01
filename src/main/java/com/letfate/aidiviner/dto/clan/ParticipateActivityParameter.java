package com.letfate.aidiviner.dto.clan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ParticipateActivityParameter {
    @NotNull(message = "活动ID不能为空")
    private Integer activityId;
    
    @NotEmpty(message = "支付方式不能为空")
    private String paymentMethod; // alipay, balance
    
    private String blessingContent;
}
