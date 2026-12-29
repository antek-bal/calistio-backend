package app.calistio.backend.dto.progression;

import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.PushPull;

public record ProgressionNodeDto(
    Long exerciseId, String name, Difficulty difficulty, PushPull movementCategory) {}
