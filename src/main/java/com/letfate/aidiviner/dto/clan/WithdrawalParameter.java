package com.letfate.aidiviner.dto.clan;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class WithdrawalParameter {
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.10", message = "最低提现金额为0.1元")
    private BigDecimal withdrawalAmount;
}
