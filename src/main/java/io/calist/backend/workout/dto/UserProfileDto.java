package io.calist.backend.workout.dto;

import io.calist.backend.workout.entity.Gender;

public record UserProfileDto(
        String username,
        String email,
        String password,
        String firstName,
        String lastName,
        Gender gender,
        Integer heightCm,
        Integer weightKg
) {
}
