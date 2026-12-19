package app.calistio.backend.dto.user;

public record LoginResponseDto(String accessToken, String tokenType, UserProfileDto user) {}
