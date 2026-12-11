package app.calistio.backend.dto.exercise;

import app.calistio.backend.entity.PushPull;

public record ExerciseDetailsDto(
        Long id,
        String name,
        String description,
        PushPull movementCategory
) {
}
