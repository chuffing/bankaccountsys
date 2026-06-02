package org.example.bank.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SystemUser {

    private Long id;

    private String username;

    private String password;

    private String realName;

    private String role;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
