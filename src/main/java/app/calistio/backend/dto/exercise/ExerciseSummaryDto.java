package app.calistio.backend.dto.exercise;

import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.PushPull;

public record ExerciseSummaryDto(
    Long id, String name, Difficulty difficulty, PushPull movementCategory) {}
