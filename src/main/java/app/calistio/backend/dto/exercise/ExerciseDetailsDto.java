package app.calistio.backend.dto.exercise;

import app.calistio.backend.entity.PushPull;
import java.util.List;

public record ExerciseDetailsDto(
    Long id,
    String name,
    String description,
    PushPull movementCategory,
    List<ExerciseMuscleDto> muscles) {}
