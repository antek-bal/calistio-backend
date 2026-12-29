package app.calistio.backend.service;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.entity.Exercise;
import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.exception.ResourceNotFoundException;
import app.calistio.backend.mapper.ExerciseMapper;
import app.calistio.backend.repository.ExerciseMuscleRepository;
import app.calistio.backend.repository.ExerciseRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExerciseService {
  private final ExerciseRepository exerciseRepository;
  private final ExerciseMuscleRepository exerciseMuscleRepository;

  @Transactional(readOnly = true)
  public List<ExerciseSummaryDto> findAll() {
    List<Exercise> exercises = exerciseRepository.findAll();

    Map<Long, List<ExerciseMuscle>> musclesByExercisesId =
        exerciseMuscleRepository.findAllWithMuscleAndExercise().stream()
            .collect(Collectors.groupingBy(em -> em.getExercise().getId()));

    return exercises.stream()
        .map(exercise ->
            ExerciseMapper.toExerciseSummaryDto(
                exercise, musclesByExercisesId.getOrDefault(exercise.getId(), List.of())))
        .toList();
  }

  @Transactional(readOnly = true)
  public ExerciseDetailsDto findById(Long id) {
    Exercise exercise =
        exerciseRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Exercise not found with id: " + id));

    List<ExerciseMuscle> exerciseMuscles =
        exerciseMuscleRepository.findAllByExerciseIdWithMuscle(exercise.getId());

    return ExerciseMapper.toExerciseDetailsDto(exercise, exerciseMuscles);
  }

  @Transactional(readOnly = true)
  public List<ExerciseSummaryDto> findByMuscleId(Long muscleId) {
    return findByMuscleId(muscleId, null);
  }

  @Transactional(readOnly = true)
  public List<ExerciseSummaryDto> findByMuscleId(Long muscleId, MuscleRole role) {
    Map<Long, List<ExerciseMuscle>> musclesByExerciseId =
        exerciseMuscleRepository.findAllWithMuscleAndExercise().stream()
            .collect(Collectors.groupingBy(em -> em.getExercise().getId()));

    return exerciseRepository.findAll().stream()
        .filter(exercise ->
            musclesByExerciseId.getOrDefault(exercise.getId(), List.of()).stream()
                .anyMatch(em ->
                    em.getMuscle().getId().equals(muscleId)
                        && (role == null || em.getMuscleRole() == role)))
        .map(exercise ->
            ExerciseMapper.toExerciseSummaryDto(
                exercise, musclesByExerciseId.getOrDefault(exercise.getId(), List.of())))
        .toList();
  }
}
