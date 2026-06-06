package org.example.bank.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateAccountRequest {

    private String username;

    private BigDecimal initialBalance;
}