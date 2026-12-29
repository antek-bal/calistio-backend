package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseMuscleDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.EngagementType;
import app.calistio.backend.entity.Exercise;
import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;
import app.calistio.backend.exception.ResourceNotFoundException;
import app.calistio.backend.repository.ExerciseMuscleRepository;
import app.calistio.backend.repository.ExerciseRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

  @Mock private ExerciseRepository exerciseRepository;
  @Mock private ExerciseMuscleRepository exerciseMuscleRepository;

  @InjectMocks private ExerciseService exerciseService;

  private static Exercise exercise(
      Long id, String name, String description, Difficulty difficulty) {
    return Exercise.builder()
        .id(id)
        .name(name)
        .description(description)
        .difficulty(difficulty)
        .build();
  }

  private static Muscle muscle(Long id, String name, PushPull pushPull, UpperLower upperLower) {
    return Muscle.builder().id(id).name(name).pushPull(pushPull).upperLower(upperLower).build();
  }

  private static ExerciseMuscle em(
      Exercise exercise, Muscle muscle, MuscleRole role, EngagementType engagementType) {
    return new ExerciseMuscle(null, engagementType, role, exercise, muscle);
  }

  @Test
  @DisplayName("Should return all exercises with resolved, conflicting, and null categories")
  void findAll_multipleExercises_mapsCategoriesCorrectly() {
    // given
    Exercise pushUp = exercise(1L, "Push-up", "Chest exercise", Difficulty.BEGINNER);
    Exercise muscleUp = exercise(2L, "Muscle-up", "Pull and push", Difficulty.ADVANCED);
    Exercise unknown = exercise(3L, "Rest", "No muscles", null);

    Muscle chest = muscle(10L, "Chest", PushPull.PUSH, UpperLower.UPPER);
    Muscle lats = muscle(20L, "Lats", PushPull.PULL, UpperLower.UPPER);

    when(exerciseRepository.findAll()).thenReturn(List.of(pushUp, muscleUp, unknown));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(
            List.of(
                em(pushUp, chest, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(muscleUp, lats, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(muscleUp, chest, MuscleRole.PRIMARY, EngagementType.DYNAMIC)));

    // when
    List<ExerciseSummaryDto> result = exerciseService.findAll();

    // then
    assertThat(result)
        .containsExactly(
            new ExerciseSummaryDto(1L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH),
            new ExerciseSummaryDto(2L, "Muscle-up", Difficulty.ADVANCED, null),
            new ExerciseSummaryDto(3L, "Rest", null, null));
  }

  @Test
  @DisplayName("Should return empty list when no exercises exist")
  void findAll_emptyExercises_returnsEmptyList() {
    // given
    when(exerciseRepository.findAll()).thenReturn(List.of());
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());

    // when
    List<ExerciseSummaryDto> result = exerciseService.findAll();

    // then
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("Should return null categories when exercises have no muscle mappings")
  void findAll_noMuscleMappings_returnsNullCategories() {
    // given
    Exercise pullUp = exercise(1L, "Pull-up", "Pull exercise", Difficulty.INTERMEDIATE);
    when(exerciseRepository.findAll()).thenReturn(List.of(pullUp));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());

    // when
    List<ExerciseSummaryDto> result = exerciseService.findAll();

    // then
    assertThat(result)
        .containsExactly(new ExerciseSummaryDto(1L, "Pull-up", Difficulty.INTERMEDIATE, null));
  }

  @Test
  @DisplayName("Should return exercise details with mapped muscles when found")
  void findById_existingExerciseWithMuscles_returnsDetailsDto() {
    // given
    Exercise pushUp = exercise(1L, "Push-up", "Standard push-up", Difficulty.BEGINNER);
    Muscle chest = muscle(10L, "Chest", PushPull.PUSH, UpperLower.UPPER);
    Muscle abs = muscle(20L, "Abs", PushPull.CORE, UpperLower.CORE);

    when(exerciseRepository.findById(1L)).thenReturn(Optional.of(pushUp));
    when(exerciseMuscleRepository.findAllByExerciseIdWithMuscle(1L))
        .thenReturn(
            List.of(
                em(pushUp, chest, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(pushUp, abs, MuscleRole.SECONDARY, EngagementType.ISOMETRIC)));

    // when
    ExerciseDetailsDto result = exerciseService.findById(1L);

    // then
    assertThat(result)
        .isEqualTo(
            new ExerciseDetailsDto(
                1L,
                "Push-up",
                "Standard push-up",
                Difficulty.BEGINNER,
                PushPull.PUSH,
                List.of(
                    new ExerciseMuscleDto(10L, "Chest", MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                    new ExerciseMuscleDto(
                        20L, "Abs", MuscleRole.SECONDARY, EngagementType.ISOMETRIC))));
  }

  @Test
  @DisplayName("Should return details with null category and empty muscles when none linked")
  void findById_existingExerciseWithoutMuscles_returnsEmptyMusclesAndNullCategory() {
    // given
    Exercise plank = exercise(2L, "Plank", "Core hold", null);
    when(exerciseRepository.findById(2L)).thenReturn(Optional.of(plank));
    when(exerciseMuscleRepository.findAllByExerciseIdWithMuscle(2L)).thenReturn(List.of());

    // when
    ExerciseDetailsDto result = exerciseService.findById(2L);

    // then
    assertThat(result)
        .isEqualTo(new ExerciseDetailsDto(2L, "Plank", "Core hold", null, null, List.of()));
  }

  @Test
  @DisplayName("Should throw ResourceNotFoundException when exercise does not exist")
  void findById_missingExercise_throwsResourceNotFoundException() {
    // given
    when(exerciseRepository.findById(99L)).thenReturn(Optional.empty());

    // when / then
    assertThatThrownBy(() -> exerciseService.findById(99L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Exercise not found with id: 99");

    verifyNoInteractions(exerciseMuscleRepository);
  }

  @Test
  @DisplayName(
      "Should filter exercises by muscleId and resolve category using all muscles of each exercise")
  void findByMuscleId_mixedExercises_filtersAndPreservesFullCategoryResolution() {
    // given
    Muscle targetMuscle = muscle(10L, "Chest", PushPull.PUSH, UpperLower.UPPER);
    Muscle lats = muscle(20L, "Lats", PushPull.PULL, UpperLower.UPPER);

    Exercise exPrimaryMatch = exercise(1L, "Push-up", null, Difficulty.BEGINNER);
    Exercise exSecondaryMatch = exercise(2L, "Pull-over", null, Difficulty.INTERMEDIATE);
    Exercise exOtherMuscle = exercise(3L, "Pull-up", null, Difficulty.INTERMEDIATE);
    Exercise exNoMuscles = exercise(4L, "Unmapped", null, null);

    when(exerciseRepository.findAll())
        .thenReturn(List.of(exPrimaryMatch, exSecondaryMatch, exOtherMuscle, exNoMuscles));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(
            List.of(
                em(exPrimaryMatch, targetMuscle, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(exSecondaryMatch, lats, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(exSecondaryMatch, targetMuscle, MuscleRole.SECONDARY, EngagementType.ISOMETRIC),
                em(exOtherMuscle, lats, MuscleRole.PRIMARY, EngagementType.DYNAMIC)));

    // when
    List<ExerciseSummaryDto> result = exerciseService.findByMuscleId(10L);

    // then
    assertThat(result)
        .containsExactly(
            new ExerciseSummaryDto(1L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH),
            new ExerciseSummaryDto(2L, "Pull-over", Difficulty.INTERMEDIATE, PushPull.PULL));
  }

  @Test
  @DisplayName("Should filter exercises by muscleId and role while preserving category resolution")
  void findByMuscleId_withRole_filtersByMuscleAndRole() {
    // given
    Muscle targetMuscle = muscle(10L, "Chest", PushPull.PUSH, UpperLower.UPPER);
    Muscle lats = muscle(20L, "Lats", PushPull.PULL, UpperLower.UPPER);

    Exercise exPrimaryMatch = exercise(1L, "Push-up", null, Difficulty.BEGINNER);
    Exercise exSecondaryMatch = exercise(2L, "Pull-over", null, Difficulty.INTERMEDIATE);

    when(exerciseRepository.findAll()).thenReturn(List.of(exPrimaryMatch, exSecondaryMatch));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(
            List.of(
                em(exPrimaryMatch, targetMuscle, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(exSecondaryMatch, lats, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
                em(
                    exSecondaryMatch,
                    targetMuscle,
                    MuscleRole.SECONDARY,
                    EngagementType.ISOMETRIC)));

    // when
    List<ExerciseSummaryDto> result = exerciseService.findByMuscleId(10L, MuscleRole.PRIMARY);

    // then
    assertThat(result)
        .containsExactly(new ExerciseSummaryDto(1L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH));
  }

  @Test
  @DisplayName("Should return empty list when no exercise targets the requested muscleId")
  void findByMuscleId_noMatchingMuscle_returnsEmptyList() {
    // given
    Exercise pushUp = exercise(1L, "Push-up", null, Difficulty.BEGINNER);
    Muscle chest = muscle(10L, "Chest", PushPull.PUSH, UpperLower.UPPER);

    when(exerciseRepository.findAll()).thenReturn(List.of(pushUp));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(List.of(em(pushUp, chest, MuscleRole.PRIMARY, EngagementType.DYNAMIC)));

    // when
    List<ExerciseSummaryDto> result = exerciseService.findByMuscleId(999L);

    // then
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("Should return empty list when there are no exercises at all")
  void findByMuscleId_emptyExercises_returnsEmptyList() {
    // given
    when(exerciseRepository.findAll()).thenReturn(List.of());
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());

    // when
    List<ExerciseSummaryDto> result = exerciseService.findByMuscleId(10L);

    // then
    assertThat(result).isEmpty();
  }
}
