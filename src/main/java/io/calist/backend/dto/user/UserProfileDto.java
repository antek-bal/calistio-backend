package io.calist.backend.dto.user;

public record UserProfileDto(
        Long id,
        String username,
        String email
) {
}
