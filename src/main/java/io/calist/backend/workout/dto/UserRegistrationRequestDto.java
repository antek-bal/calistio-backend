package io.calist.backend.workout.dto;

import io.calist.backend.workout.entity.Gender;

public record UserRegistrationRequestDto(
        String username,
        String email,
        String password,
        String firstName,
        String lastName
) {
}
