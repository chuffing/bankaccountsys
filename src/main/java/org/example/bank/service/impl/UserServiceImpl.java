package org.example.bank.service.impl;

import org.example.bank.dto.CreateUserRequest;
import org.example.bank.dto.LoginRequest;
import org.example.bank.entity.SystemUser;
import org.example.bank.exception.BusinessException;
import org.example.bank.mapper.SystemUserMapper;
import org.example.bank.service.UserService;
import org.example.bank.utils.JwtUtil;
import org.example.bank.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
            throw new BusinessException("登录参数不能为空");
        }

        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new BusinessException("密码不能为空");
        }

        SystemUser user = systemUserMapper.findByUsername(username.trim());

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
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

    @Override
    public void createUser(CreateUserRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        String realName = request.getRealName();
        String role = request.getRole();

        SystemUser existUser = systemUserMapper.findByUsername(username.trim());

        if(existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        SystemUser user = new SystemUser();
        user.setUsername(username.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName == null ? "" : realName.trim());
        user.setRole(role);
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());

        int rows = systemUserMapper.insertUser(user);

        if (rows != 1) {
            throw new BusinessException("创建用户失败");
        }

    }
}
