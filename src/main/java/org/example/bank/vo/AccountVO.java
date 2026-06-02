package org.example.bank.vo;

import java.math.BigDecimal;

public class AccountVO {

    private String accountNo;
    private String username;
    private BigDecimal balance;
    private Integer status;

    public String getAccountNo() {
        return accountNo;
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Integer getStatus() {
        return status;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}