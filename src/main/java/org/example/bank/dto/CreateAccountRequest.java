package org.example.bank.dto;

import java.math.BigDecimal;

public class CreateAccountRequest {

    private String username;
    private BigDecimal initialBalance;

    public String getUsername() {
        return username;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
}