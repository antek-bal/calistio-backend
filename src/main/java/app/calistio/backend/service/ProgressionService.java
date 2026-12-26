package app.calistio.backend.service;

import app.calistio.backend.dto.progression.ProgressionGraphDto;
import app.calistio.backend.dto.progression.ProgressionNodeDto;
import app.calistio.backend.entity.Exercise;
import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.ExerciseProgression;
import app.calistio.backend.exception.ResourceNotFoundException;
import app.calistio.backend.mapper.ExerciseMapper;
import app.calistio.backend.repository.ExerciseMuscleRepository;
import app.calistio.backend.repository.ExerciseProgressionRepository;
import app.calistio.backend.repository.ExerciseRepository;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProgressionService {
  private final ExerciseRepository exerciseRepository;
  private final ExerciseMuscleRepository exerciseMuscleRepository;
  private final ExerciseProgressionRepository exerciseProgressionRepository;

  @Transactional(readOnly = true)
  public ProgressionGraphDto getFullGraph() {
    List<Exercise> exercises = exerciseRepository.findAll();
    Map<Long, List<ExerciseMuscle>> musclesByExerciseId = loadMusclesByExerciseId();
    List<ExerciseProgression> progressions = exerciseProgressionRepository.findAll();

    List<ProgressionNodeDto> nodes =
        exercises.stream()
            .map(
                exercise ->
                    ExerciseMapper.toProgressionNodeDto(
                        exercise, musclesByExerciseId.getOrDefault(exercise.getId(), List.of())))
            .toList();

    return ExerciseMapper.toProgressionGraphDto(nodes, progressions);
  }

  @Transactional(readOnly = true)
  public ProgressionGraphDto getProgressionForExercise(Long exerciseId) {
    exerciseRepository
        .findById(exerciseId)
        .orElseThrow(
            () -> new ResourceNotFoundException("Exercise not found with id: " + exerciseId));

    List<Exercise> exercises = exerciseRepository.findAll();
    List<ExerciseProgression> progressions = exerciseProgressionRepository.findAll();

    Map<Long, List<Long>> childrenByParentId = new HashMap<>();
    Map<Long, List<Long>> parentsByChildId = new HashMap<>();

    for (ExerciseProgression progression : progressions) {
      Long parentId = progression.getParentExercise().getId();
      Long childId = progression.getExercise().getId();
      childrenByParentId.computeIfAbsent(parentId, k -> new ArrayList<>()).add(childId);
      parentsByChildId.computeIfAbsent(childId, k -> new ArrayList<>()).add(parentId);
    }

    Set<Long> relevantIds = new HashSet<>();
    relevantIds.add(exerciseId);
    collectReachable(exerciseId, parentsByChildId, relevantIds);
    collectReachable(exerciseId, childrenByParentId, relevantIds);

    List<ExerciseProgression> relevantEdges =
        progressions.stream()
            .filter(
                p ->
                    relevantIds.contains(p.getParentExercise().getId())
                        && relevantIds.contains(p.getExercise().getId()))
            .toList();

    Map<Long, List<ExerciseMuscle>> musclesByExerciseId = loadMusclesByExerciseId();

    List<ProgressionNodeDto> nodes =
        exercises.stream()
            .filter(exercise -> relevantIds.contains(exercise.getId()))
            .map(
                exercise ->
                    ExerciseMapper.toProgressionNodeDto(
                        exercise, musclesByExerciseId.getOrDefault(exercise.getId(), List.of())))
            .toList();

    return ExerciseMapper.toProgressionGraphDto(nodes, relevantEdges);
  }

  private Map<Long, List<ExerciseMuscle>> loadMusclesByExerciseId() {
    return exerciseMuscleRepository.findAllWithMuscleAndExercise().stream()
        .collect(Collectors.groupingBy(em -> em.getExercise().getId()));
  }

  private void collectReachable(
      Long startId, Map<Long, List<Long>> adjacency, Set<Long> visited) {
    Deque<Long> queue = new ArrayDeque<>();
    queue.add(startId);

    while (!queue.isEmpty()) {
      Long currentId = queue.poll();
      for (Long nextId : adjacency.getOrDefault(currentId, List.of())) {
        if (visited.add(nextId)) {
          queue.add(nextId);
        }
      }
    }
  }
}

