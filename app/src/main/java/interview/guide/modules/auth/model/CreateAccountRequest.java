package interview.guide.modules.auth.model;

import jakarta.validation.constraints.NotBlank;

public record CreateAccountRequest(
    @NotBlank(message = "请输入账号") String username,
    @NotBlank(message = "请输入密码") String password) {}
