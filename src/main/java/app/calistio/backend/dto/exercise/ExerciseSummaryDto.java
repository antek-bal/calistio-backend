package app.calistio.backend.dto.exercise;

import app.calistio.backend.entity.PushPull;

public record ExerciseSummaryDto(
        Long id,
        String name,
        PushPull movementCategory
) {
}
