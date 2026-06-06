package org.example.bank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bank.annotation.RequireRole;
import org.example.bank.common.Result;
import org.example.bank.dto.CreateUserRequest;
import org.example.bank.dto.LoginRequest;
import org.example.bank.service.UserService;
import org.example.bank.vo.LoginVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginRequest request) {
        LoginVO loginVO = userService.login(request);
        return Result.success(loginVO);
    }

    @RequireRole({"ADMIN"})
    @PostMapping
    public Result<Void> createUser(@RequestBody @Valid CreateUserRequest request) {
        userService.createUser(request);
        return Result.success(null);
    }
}
