package interview.guide.modules.auth.model;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(@NotBlank(message = "请输入新密码") String newPassword) {}
