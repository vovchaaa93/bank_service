package com.bank.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
public class TransferRequest {
    @NotBlank
    @Size(min = 16, max = 16)
    private String fromCardNumber;

    @NotBlank
    @Size(min = 16, max = 16)
    private String toCardNumber;

    @NotNull
    @DecimalMin(value = "0.01")
    @DecimalMax(value = "1000000.00")
    private BigDecimal amount;

    @Size(max = 255)
    private String description;

    public String getFromCardNumber() {
        return fromCardNumber;
    }

    public void setFromCardNumber(String fromCardNumber) {
        this.fromCardNumber = fromCardNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getToCardNumber() {
        return toCardNumber;
    }

    public void setToCardNumber(String toCardNumber) {
        this.toCardNumber = toCardNumber;
    }
}