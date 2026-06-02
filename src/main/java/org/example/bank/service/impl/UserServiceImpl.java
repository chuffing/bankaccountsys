package org.example.bank.service.impl;

import org.example.bank.dto.LoginRequest;
import org.example.bank.entity.SystemUser;
import org.example.bank.mapper.SystemUserMapper;
import org.example.bank.service.UserService;
import org.example.bank.utils.JwtUtil;
import org.example.bank.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private SystemUserMapper systemUserMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginRequest request) {
        if (request == null) {
            throw new RuntimeException("登录参数不能为空");
        }

        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }

        SystemUser user = systemUserMapper.findByUsername(username.trim());

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );

        return new LoginVO(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                token
        );
    }
}
