package org.example.bank.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {

    private Long id;
    private String username;
    private String realName;
    private String role;
    private String token;
}
