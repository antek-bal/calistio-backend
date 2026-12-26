package app.calistio.backend.controller;

import app.calistio.backend.dto.muscle.MuscleDto;
import app.calistio.backend.service.MuscleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/muscles")
@RequiredArgsConstructor
public class MuscleController {
  private final MuscleService muscleService;

  @GetMapping
  public ResponseEntity<List<MuscleDto>> getMuscles() {
    List<MuscleDto> muscles = muscleService.findAll();
    return ResponseEntity.ok(muscles);
  }
}
