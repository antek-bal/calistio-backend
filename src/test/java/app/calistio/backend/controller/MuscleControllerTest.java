package app.calistio.backend.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.calistio.backend.dto.muscle.MuscleDto;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;
import app.calistio.backend.exception.GlobalExceptionHandler;
import app.calistio.backend.service.MuscleService;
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
class MuscleControllerTest {

  @Mock private MuscleService muscleService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new MuscleController(muscleService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  @DisplayName("Should return 200 OK with list of MuscleDto")
  void getMuscles_returnsMusclesList() throws Exception {
    // given
    when(muscleService.findAll())
        .thenReturn(
            List.of(
                new MuscleDto(1L, "Bicep", PushPull.PULL, UpperLower.UPPER),
                new MuscleDto(2L, "Tricep", PushPull.PUSH, UpperLower.UPPER)));

    // when / then
    mockMvc
        .perform(get("/api/muscles"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("Bicep"))
        .andExpect(jsonPath("$[0].pushPull").value("PULL"))
        .andExpect(jsonPath("$[0].upperLower").value("UPPER"))
        .andExpect(jsonPath("$[1].id").value(2))
        .andExpect(jsonPath("$[1].name").value("Tricep"));

    verify(muscleService).findAll();
  }

  @Test
  @DisplayName("Should return 200 OK with empty JSON array when no muscles exist")
  void getMuscles_emptyList_returnsEmptyArray() throws Exception {
    // given
    when(muscleService.findAll()).thenReturn(List.of());

    // when / then
    mockMvc
        .perform(get("/api/muscles"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  @DisplayName("Should return 500 Internal Server Error when service throws unexpected exception")
  void getMuscles_unexpectedException_returns500() throws Exception {
    // given
    when(muscleService.findAll()).thenThrow(new RuntimeException("DB error"));

    // when / then
    mockMvc
        .perform(get("/api/muscles"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.message").value("An unexpected error occurred"));
  }
}
