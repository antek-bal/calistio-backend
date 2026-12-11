package app.calistio.backend.dto.progression;

import app.calistio.backend.entity.PushPull;

public record ProgressionNodeDto(
        Long exerciseId,
        String name,
        PushPull movementCategory
) {
}
