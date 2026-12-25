package interview.guide.modules.auth.model;

import java.time.LocalDateTime;

public record UserAccountResponse(
    Long id,
    String username,
    AccountRole role,
    boolean enabled,
    LocalDateTime createdAt) {}
