package app.calistio.backend.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.calistio.backend.dto.progression.ProgressionEdgeDto;
import app.calistio.backend.dto.progression.ProgressionGraphDto;
import app.calistio.backend.dto.progression.ProgressionNodeDto;
import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.exception.GlobalExceptionHandler;
import app.calistio.backend.exception.ResourceNotFoundException;
import app.calistio.backend.service.ProgressionService;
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
class ProgressionControllerTest {

  @Mock private ProgressionService progressionService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new ProgressionController(progressionService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  @DisplayName("Should return 200 OK with full progression graph")
  void getFullProgressionGraph_returnsGraph() throws Exception {
    // given
    ProgressionGraphDto graph =
        new ProgressionGraphDto(
            List.of(
                new ProgressionNodeDto(1L, "Incline Push-up", Difficulty.FOUNDATION, PushPull.PUSH),
                new ProgressionNodeDto(2L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH)),
            List.of(new ProgressionEdgeDto(1L, 2L)));
    when(progressionService.getFullGraph()).thenReturn(graph);

    // when / then
    mockMvc
        .perform(get("/api/progression"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nodes.length()").value(2))
        .andExpect(jsonPath("$.nodes[0].exerciseId").value(1))
        .andExpect(jsonPath("$.nodes[0].name").value("Incline Push-up"))
        .andExpect(jsonPath("$.nodes[0].difficulty").value("FOUNDATION"))
        .andExpect(jsonPath("$.nodes[0].movementCategory").value("PUSH"))
        .andExpect(jsonPath("$.nodes[1].difficulty").value("BEGINNER"))
        .andExpect(jsonPath("$.edges.length()").value(1))
        .andExpect(jsonPath("$.edges[0].parentExerciseId").value(1))
        .andExpect(jsonPath("$.edges[0].exerciseId").value(2));

    verify(progressionService).getFullGraph();
  }

  @Test
  @DisplayName("Should return 200 OK with empty progression graph when none exist")
  void getFullProgressionGraph_emptyGraph_returnsEmptyArrays() throws Exception {
    // given
    when(progressionService.getFullGraph())
        .thenReturn(new ProgressionGraphDto(List.of(), List.of()));

    // when / then
    mockMvc
        .perform(get("/api/progression"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nodes.length()").value(0))
        .andExpect(jsonPath("$.edges.length()").value(0));
  }

  @Test
  @DisplayName("Should return 200 OK with progression subgraph for exercise")
  void getExerciseProgression_existingId_returnsSubgraph() throws Exception {
    // given
    ProgressionGraphDto subgraph =
        new ProgressionGraphDto(
            List.of(new ProgressionNodeDto(2L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH)),
            List.of());
    when(progressionService.getProgressionForExercise(2L)).thenReturn(subgraph);

    // when / then
    mockMvc
        .perform(get("/api/progression/2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nodes.length()").value(1))
        .andExpect(jsonPath("$.nodes[0].exerciseId").value(2))
        .andExpect(jsonPath("$.nodes[0].difficulty").value("BEGINNER"))
        .andExpect(jsonPath("$.edges.length()").value(0));

    verify(progressionService).getProgressionForExercise(2L);
  }

  @Test
  @DisplayName("Should return 404 Not Found when exercise for progression does not exist")
  void getExerciseProgression_missingId_returns404() throws Exception {
    // given
    when(progressionService.getProgressionForExercise(999L))
        .thenThrow(new ResourceNotFoundException("Exercise not found with id: 999"));

    // when / then
    mockMvc
        .perform(get("/api/progression/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").value("Exercise not found with id: 999"));
  }
}
