package app.calistio.backend.mapper;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseMuscleDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.dto.progression.ProgressionEdgeDto;
import app.calistio.backend.dto.progression.ProgressionGraphDto;
import app.calistio.backend.dto.progression.ProgressionNodeDto;
import app.calistio.backend.entity.Exercise;
import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.ExerciseProgression;
import app.calistio.backend.service.MovementCategoryResolver;
import java.util.Collection;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExerciseMapper {

  public static ExerciseDetailsDto toExerciseDetailsDto(
      Exercise entity, Collection<ExerciseMuscle> exerciseMuscles) {

    List<ExerciseMuscleDto> exerciseMusclesDto =
        exerciseMuscles == null
            ? List.of()
            : exerciseMuscles.stream().map(ExerciseMapper::toExerciseMuscleDto).toList();

    return new ExerciseDetailsDto(
        entity.getId(),
        entity.getName(),
        entity.getDescription(),
        entity.getDifficulty(),
        MovementCategoryResolver.resolve(exerciseMuscles),
        exerciseMusclesDto);
  }

  public static ExerciseSummaryDto toExerciseSummaryDto(
      Exercise entity, Collection<ExerciseMuscle> exerciseMuscles) {
    return new ExerciseSummaryDto(
        entity.getId(),
        entity.getName(),
        entity.getDifficulty(),
        MovementCategoryResolver.resolve(exerciseMuscles));
  }

  public static ProgressionNodeDto toProgressionNodeDto(
      Exercise entity, Collection<ExerciseMuscle> exerciseMuscles) {
    return new ProgressionNodeDto(
        entity.getId(),
        entity.getName(),
        entity.getDifficulty(),
        MovementCategoryResolver.resolve(exerciseMuscles));
  }

  public static ProgressionEdgeDto toProgressionEdgeDto(ExerciseProgression progression) {
    return new ProgressionEdgeDto(
        progression.getParentExercise().getId(), progression.getExercise().getId());
  }

  public static ProgressionGraphDto toProgressionGraphDto(
      List<ProgressionNodeDto> nodes, Collection<ExerciseProgression> progressions) {
    List<ProgressionEdgeDto> edges =
        progressions == null
            ? List.of()
            : progressions.stream().map(ExerciseMapper::toProgressionEdgeDto).toList();

    return new ProgressionGraphDto(nodes == null ? List.of() : nodes, edges);
  }

  private static ExerciseMuscleDto toExerciseMuscleDto(ExerciseMuscle em) {
    return new ExerciseMuscleDto(
        em.getMuscle().getId(),
        em.getMuscle().getName(),
        em.getMuscleRole(),
        em.getEngagementType());
  }
}
