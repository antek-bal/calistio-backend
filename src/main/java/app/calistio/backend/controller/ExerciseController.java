package app.calistio.backend.controller;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.service.ExerciseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

public class ExerciseController {
    private ExerciseService exerciseService;

    @GetMapping
    public ResponseEntity<List<ExerciseSummaryDto>> getAllExercises() {
        List<ExerciseSummaryDto> exercises = exerciseService.findAll();
        return ResponseEntity.ok(exercises);
    }

    @GetMapping
    public ResponseEntity<ExerciseDetailsDto> getExerciseDetails() {
        ExerciseDetailsDto exercise = exerciseService.findById();
    }
}
