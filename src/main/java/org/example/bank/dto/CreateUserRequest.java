package org.example.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateUserRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String realName;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "ADMIN|TELLER|USER", message = "角色只能是ADMIN、TELLER或USER")
    private String role;
}
