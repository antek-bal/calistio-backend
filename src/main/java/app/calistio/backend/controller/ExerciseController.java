package app.calistio.backend.controller;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.service.ExerciseService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {
  private final ExerciseService exerciseService;

  @GetMapping
  public ResponseEntity<List<ExerciseSummaryDto>> getAllExercises() {
    List<ExerciseSummaryDto> exercises = exerciseService.findAll();
    return ResponseEntity.ok(exercises);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ExerciseDetailsDto> getExerciseDetails(@PathVariable Long id) {
    ExerciseDetailsDto exercise = exerciseService.findById(id);
    return ResponseEntity.ok(exercise);
  }
}
