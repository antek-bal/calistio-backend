package app.calistio.backend.controller;

import app.calistio.backend.dto.progression.ProgressionGraphDto;
import app.calistio.backend.service.ProgressionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/progression")
@RequiredArgsConstructor
public class ProgressionController {
  private final ProgressionService progressionService;

  @GetMapping
  public ResponseEntity<ProgressionGraphDto> getFullProgressionGraph() {
    return ResponseEntity.ok(progressionService.getFullGraph());
  }

  @GetMapping("/{exerciseId}")
  public ResponseEntity<ProgressionGraphDto> getExerciseProgression(@PathVariable Long exerciseId) {
    return ResponseEntity.ok(progressionService.getProgressionForExercise(exerciseId));
  }
}

