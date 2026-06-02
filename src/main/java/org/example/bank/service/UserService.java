package org.example.bank.service;

import org.example.bank.dto.LoginRequest;
import org.example.bank.vo.LoginVO;

public interface UserService {

    LoginVO login(LoginRequest request);
}
