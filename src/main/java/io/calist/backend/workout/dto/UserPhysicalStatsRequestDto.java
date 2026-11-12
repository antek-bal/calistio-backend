package io.calist.backend.workout.dto;

import io.calist.backend.workout.entity.Gender;

public record UserPhysicalStatsRequestDto(
        Gender gender,
        Integer heightCm,
        Integer weightKg
) {
}
