package app.calistio.backend.controller;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.service.ExerciseService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {
  private final ExerciseService exerciseService;

  @GetMapping
  public ResponseEntity<List<ExerciseSummaryDto>> getExercises(
      @RequestParam(required = false) Long muscleId) {
    List<ExerciseSummaryDto> exercises =
        (muscleId != null) ? exerciseService.findByMuscleId(muscleId) : exerciseService.findAll();
    return ResponseEntity.ok(exercises);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ExerciseDetailsDto> getExerciseDetails(@PathVariable Long id) {
    ExerciseDetailsDto exercise = exerciseService.findById(id);
    return ResponseEntity.ok(exercise);
  }
}
