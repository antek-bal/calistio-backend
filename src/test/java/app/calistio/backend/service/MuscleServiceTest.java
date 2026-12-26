package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import app.calistio.backend.dto.muscle.MuscleDto;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;
import app.calistio.backend.repository.MuscleRepository;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MuscleServiceTest {

  @Mock private MuscleRepository muscleRepository;

  @InjectMocks private MuscleService muscleService;

  @Test
  @DisplayName("Should return mapped MuscleDto list preserving repository order")
  void findAll_multipleMuscles_returnsMappedDtosInOrder() {
    // given
    Muscle bicep =
        Muscle.builder()
            .id(1L)
            .name("Bicep")
            .pushPull(PushPull.PULL)
            .upperLower(UpperLower.UPPER)
            .build();
    Muscle tricep =
        Muscle.builder()
            .id(2L)
            .name("Tricep")
            .pushPull(PushPull.PUSH)
            .upperLower(UpperLower.UPPER)
            .build();
    Muscle abs =
        Muscle.builder()
            .id(3L)
            .name("Rectus abdominis")
            .pushPull(PushPull.CORE)
            .upperLower(UpperLower.CORE)
            .build();
    Muscle quads =
        Muscle.builder()
            .id(4L)
            .name("Quadriceps")
            .pushPull(PushPull.PUSH)
            .upperLower(UpperLower.LOWER)
            .build();

    when(muscleRepository.findAll()).thenReturn(List.of(bicep, tricep, abs, quads));

    // when
    List<MuscleDto> result = muscleService.findAll();

    // then
    assertThat(result)
        .containsExactly(
            new MuscleDto(1L, "Bicep", PushPull.PULL, UpperLower.UPPER),
            new MuscleDto(2L, "Tricep", PushPull.PUSH, UpperLower.UPPER),
            new MuscleDto(3L, "Rectus abdominis", PushPull.CORE, UpperLower.CORE),
            new MuscleDto(4L, "Quadriceps", PushPull.PUSH, UpperLower.LOWER));
    verify(muscleRepository, times(1)).findAll();
  }

  @Test
  @DisplayName("Should return empty list when repository returns no muscles")
  void findAll_emptyRepository_returnsEmptyList() {
    // given
    when(muscleRepository.findAll()).thenReturn(List.of());

    // when
    List<MuscleDto> result = muscleService.findAll();

    // then
    assertThat(result).isEmpty();
    verify(muscleRepository, times(1)).findAll();
  }
}
