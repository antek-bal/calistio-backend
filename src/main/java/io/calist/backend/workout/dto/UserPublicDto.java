package io.calist.backend.workout.dto;

public record UserPublicDto(
        Long id,
        String username,
        String firstName
) {
}
