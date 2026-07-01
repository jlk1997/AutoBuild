package com.letfate.aidiviner.dto.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AlipayCreateOrderParameter {
    @NotNull(message="金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额必须大于等于0.01")
    @Digits(integer = 5, fraction = 2, message = "充值金额格式不正确")
    private BigDecimal money;
} 