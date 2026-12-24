package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.config.JwtUtil;
import com.shixian.dto.AuthDtos.AuthResponse;
import com.shixian.dto.AuthDtos.LoginRequest;
import com.shixian.dto.AuthDtos.RegisterRequest;
import com.shixian.dto.AuthDtos.UserVO;
import com.shixian.entity.User;
import com.shixian.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String nickname = request.nickname().trim();
        if (nickname.isEmpty()) {
            throw BizException.badRequest("请输入昵称");
        }
        if (userMapper.findByUsername(username) != null) {
            throw BizException.conflict("用户名已被使用，请换一个");
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname(nickname);
        userMapper.insert(user);
        return buildAuth(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.username().trim());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw BizException.unauthorized("用户名或密码错误");
        }
        return buildAuth(user);
    }

    public UserVO currentUser(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BizException.unauthorized("账号不存在或登录状态已失效");
        }
        return toVO(user);
    }

    private AuthResponse buildAuth(User user) {
        String token = jwtUtil.generate(user.getId(), user.getUsername());
        return new AuthResponse(token, toVO(user));
    }

    private UserVO toVO(User user) {
        return new UserVO(user.getId(), user.getUsername(), user.getNickname());
    }
}
