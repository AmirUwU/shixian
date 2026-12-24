package com.shixian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "请输入用户名")
            @Pattern(regexp = "^[A-Za-z0-9_]{3,30}$", message = "用户名需为 3-30 位字母、数字或下划线")
            String username,
            @NotBlank(message = "请输入密码")
            @Size(min = 6, max = 64, message = "密码长度需为 6-64 位")
            String password,
            @NotBlank(message = "请输入昵称")
            @Size(max = 20, message = "昵称最多 20 个字")
            String nickname
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "请输入用户名")
            String username,
            @NotBlank(message = "请输入密码")
            String password
    ) {
    }

    public record UserVO(Long id, String username, String nickname) {
    }

    public record AuthResponse(String token, UserVO user) {
    }
}
