package app.calistio.backend.dto.muscle;

import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;

public record MuscleDto(
        Long id,
        String name,
        PushPull pushPull,
        UpperLower upperLower
) {
}
