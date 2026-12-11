package app.calistio.backend.dto.progression;

public record ProgressionEdgeDto(
        Long parentExerciseId,
        Long exerciseId
) {
}
