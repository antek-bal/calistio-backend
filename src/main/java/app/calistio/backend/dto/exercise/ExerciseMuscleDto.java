package app.calistio.backend.dto.exercise;

import app.calistio.backend.entity.EngagementType;
import app.calistio.backend.entity.MuscleRole;

public record ExerciseMuscleDto(
        Long muscleId,
        String muscleName,
        MuscleRole muscleRole,
        EngagementType engagementType
) {
}
