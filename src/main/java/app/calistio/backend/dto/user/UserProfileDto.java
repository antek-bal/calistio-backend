package app.calistio.backend.dto.user;

public record UserProfileDto(
        Long id,
        String username,
        String email
) {
}
