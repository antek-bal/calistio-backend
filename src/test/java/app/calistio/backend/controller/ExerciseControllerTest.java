package app.calistio.backend.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseMuscleDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.EngagementType;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.exception.GlobalExceptionHandler;
import app.calistio.backend.exception.ResourceNotFoundException;
import app.calistio.backend.service.ExerciseService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ExerciseControllerTest {

  @Mock private ExerciseService exerciseService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new ExerciseController(exerciseService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  @DisplayName("Should call findAll and return 200 OK when muscleId param is omitted")
  void getExercises_noMuscleId_returnsAllExercises() throws Exception {
    // given
    when(exerciseService.findAll())
        .thenReturn(
            List.of(
                new ExerciseSummaryDto(1L, "Pull-up", Difficulty.INTERMEDIATE, PushPull.PULL),
                new ExerciseSummaryDto(2L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH)));

    // when / then
    mockMvc
        .perform(get("/api/exercises"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("Pull-up"))
        .andExpect(jsonPath("$[0].difficulty").value("INTERMEDIATE"))
        .andExpect(jsonPath("$[0].movementCategory").value("PULL"))
        .andExpect(jsonPath("$[1].id").value(2))
        .andExpect(jsonPath("$[1].difficulty").value("BEGINNER"))
        .andExpect(jsonPath("$[1].movementCategory").value("PUSH"));

    verify(exerciseService).findAll();
    verify(exerciseService, never()).findByMuscleId(org.mockito.ArgumentMatchers.anyLong());
  }

  @Test
  @DisplayName("Should return empty array when no exercises exist")
  void getExercises_emptyList_returnsEmptyJsonArray() throws Exception {
    // given
    when(exerciseService.findAll()).thenReturn(List.of());

    // when / then
    mockMvc
        .perform(get("/api/exercises"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  @DisplayName("Should call findByMuscleId and return filtered exercises when muscleId is set")
  void getExercises_withMuscleId_returnsFilteredExercises() throws Exception {
    // given
    when(exerciseService.findByMuscleId(3L))
        .thenReturn(
            List.of(new ExerciseSummaryDto(1L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH)));

    // when / then
    mockMvc
        .perform(get("/api/exercises").param("muscleId", "3"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("Push-up"))
        .andExpect(jsonPath("$[0].difficulty").value("BEGINNER"));

    verify(exerciseService).findByMuscleId(3L);
    verify(exerciseService, never()).findAll();
  }

  @Test
  @DisplayName("Should call findByMuscleId with role when both muscleId and role are set")
  void getExercises_withMuscleIdAndRole_returnsFilteredExercises() throws Exception {
    // given
    when(exerciseService.findByMuscleId(3L, MuscleRole.PRIMARY))
        .thenReturn(
            List.of(new ExerciseSummaryDto(1L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH)));

    // when / then
    mockMvc
        .perform(get("/api/exercises").param("muscleId", "3").param("role", "PRIMARY"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("Push-up"))
        .andExpect(jsonPath("$[0].difficulty").value("BEGINNER"));

    verify(exerciseService).findByMuscleId(3L, MuscleRole.PRIMARY);
    verify(exerciseService, never()).findAll();
  }

  @Test
  @DisplayName("Should return empty array when no exercises match muscleId")
  void getExercises_withNonMatchingMuscleId_returnsEmptyArray() throws Exception {
    // given
    when(exerciseService.findByMuscleId(99L)).thenReturn(List.of());

    // when / then
    mockMvc
        .perform(get("/api/exercises").param("muscleId", "99"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  @DisplayName("Should return 200 OK with exercise details and muscles")
  void getExerciseDetails_existingId_returnsDetails() throws Exception {
    // given
    ExerciseDetailsDto details =
        new ExerciseDetailsDto(
            1L,
            "Push-up",
            "Classic push-up",
            Difficulty.BEGINNER,
            PushPull.PUSH,
            List.of(
                new ExerciseMuscleDto(10L, "Chest", MuscleRole.PRIMARY, EngagementType.DYNAMIC)));
    when(exerciseService.findById(1L)).thenReturn(details);

    // when / then
    mockMvc
        .perform(get("/api/exercises/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("Push-up"))
        .andExpect(jsonPath("$.description").value("Classic push-up"))
        .andExpect(jsonPath("$.difficulty").value("BEGINNER"))
        .andExpect(jsonPath("$.movementCategory").value("PUSH"))
        .andExpect(jsonPath("$.muscles[0].muscleId").value(10))
        .andExpect(jsonPath("$.muscles[0].muscleName").value("Chest"))
        .andExpect(jsonPath("$.muscles[0].muscleRole").value("PRIMARY"))
        .andExpect(jsonPath("$.muscles[0].engagementType").value("DYNAMIC"));

    verify(exerciseService).findById(1L);
  }

  @Test
  @DisplayName("Should return 404 Not Found when exercise does not exist")
  void getExerciseDetails_missingId_returns404() throws Exception {
    // given
    when(exerciseService.findById(999L))
        .thenThrow(new ResourceNotFoundException("Exercise not found with id: 999"));

    // when / then
    mockMvc
        .perform(get("/api/exercises/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").value("Exercise not found with id: 999"));
  }
}
