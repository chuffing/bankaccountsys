package org.example.bank.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Account {

    private Long id;

    private String accountNo;

    private String username;

    private BigDecimal balance;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}