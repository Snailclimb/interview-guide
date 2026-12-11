package interview.guide.modules.auth.model;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull(message = "请指定账号状态") Boolean enabled) {}
