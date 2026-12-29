package app.calistio.backend.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import app.calistio.backend.dto.exercise.ExerciseDetailsDto;
import app.calistio.backend.dto.exercise.ExerciseMuscleDto;
import app.calistio.backend.dto.exercise.ExerciseSummaryDto;
import app.calistio.backend.dto.progression.ProgressionEdgeDto;
import app.calistio.backend.dto.progression.ProgressionGraphDto;
import app.calistio.backend.dto.progression.ProgressionNodeDto;
import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.EngagementType;
import app.calistio.backend.entity.Exercise;
import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.ExerciseProgression;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ExerciseMapperTest {

  private static Exercise exercise(Long id, String name, String description) {
    return exercise(id, name, description, null);
  }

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

  private static ExerciseMuscle exerciseMuscle(
      Muscle muscle, MuscleRole role, EngagementType engagementType) {
    ExerciseMuscle em = new ExerciseMuscle();
    em.setMuscle(muscle);
    em.setMuscleRole(role);
    em.setEngagementType(engagementType);
    return em;
  }

  private static ExerciseProgression progression(Long id, Exercise parent, Exercise child) {
    ExerciseProgression progression = new ExerciseProgression();
    progression.setId(id);
    progression.setParentExercise(parent);
    progression.setExercise(child);
    return progression;
  }

  @Test
  @DisplayName("Should map exercise details, movement category and muscles when valid")
  void toExerciseDetailsDto_validEntityAndMuscles_returnsMappedDetailsDto() {
    // given
    Exercise entity = exercise(1L, "Push-up", "Standard bodyweight push-up", Difficulty.BEGINNER);
    Muscle chest = muscle(10L, "Pectoralis Major", PushPull.PUSH, UpperLower.UPPER);
    Muscle abs = muscle(20L, "Rectus Abdominis", PushPull.CORE, UpperLower.CORE);
    List<ExerciseMuscle> muscles =
        List.of(
            exerciseMuscle(chest, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
            exerciseMuscle(abs, MuscleRole.SECONDARY, EngagementType.ISOMETRIC));

    // when
    ExerciseDetailsDto result = ExerciseMapper.toExerciseDetailsDto(entity, muscles);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.name()).isEqualTo("Push-up");
    assertThat(result.description()).isEqualTo("Standard bodyweight push-up");
    assertThat(result.difficulty()).isEqualTo(Difficulty.BEGINNER);
    assertThat(result.movementCategory()).isEqualTo(PushPull.PUSH);
    assertThat(result.muscles())
        .containsExactly(
            new ExerciseMuscleDto(
                10L, "Pectoralis Major", MuscleRole.PRIMARY, EngagementType.DYNAMIC),
            new ExerciseMuscleDto(
                20L, "Rectus Abdominis", MuscleRole.SECONDARY, EngagementType.ISOMETRIC));
  }

  @Test
  @DisplayName("Should return empty muscles list and null category when muscles is null")
  void toExerciseDetailsDto_nullMuscles_returnsEmptyMusclesAndNullCategory() {
    // given
    Exercise entity = exercise(2L, "Plank", "Isometric core hold");

    // when
    ExerciseDetailsDto result = ExerciseMapper.toExerciseDetailsDto(entity, null);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(2L);
    assertThat(result.name()).isEqualTo("Plank");
    assertThat(result.description()).isEqualTo("Isometric core hold");
    assertThat(result.difficulty()).isNull();
    assertThat(result.movementCategory()).isNull();
    assertThat(result.muscles()).isEmpty();
  }

  @Test
  @DisplayName("Should return empty muscles list and null category when muscles is empty")
  void toExerciseDetailsDto_emptyMuscles_returnsEmptyMusclesAndNullCategory() {
    // given
    Exercise entity = exercise(3L, "Squat", "Bodyweight squat");

    // when
    ExerciseDetailsDto result = ExerciseMapper.toExerciseDetailsDto(entity, List.of());

    // then
    assertThat(result).isNotNull();
    assertThat(result.movementCategory()).isNull();
    assertThat(result.muscles()).isEmpty();
  }

  @Test
  @DisplayName(
      "Should return null movement category and map all muscles when primary categories conflict")
  void toExerciseDetailsDto_conflictingPrimaryMuscles_returnsNullCategoryAndMappedMuscles() {
    // given
    Exercise entity = exercise(4L, "Muscle-up", "Explosive pull and dip transition");
    Muscle lats = muscle(11L, "Latissimus Dorsi", PushPull.PULL, UpperLower.UPPER);
    Muscle triceps = muscle(12L, "Triceps Brachii", PushPull.PUSH, UpperLower.UPPER);
    List<ExerciseMuscle> muscles =
        List.of(
            exerciseMuscle(lats, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
            exerciseMuscle(triceps, MuscleRole.PRIMARY, EngagementType.DYNAMIC));

    // when
    ExerciseDetailsDto result = ExerciseMapper.toExerciseDetailsDto(entity, muscles);

    // then
    assertThat(result).isNotNull();
    assertThat(result.movementCategory()).isNull();
    assertThat(result.muscles())
        .containsExactly(
            new ExerciseMuscleDto(
                11L, "Latissimus Dorsi", MuscleRole.PRIMARY, EngagementType.DYNAMIC),
            new ExerciseMuscleDto(
                12L, "Triceps Brachii", MuscleRole.PRIMARY, EngagementType.DYNAMIC));
  }

  @Test
  @DisplayName("Should map exercise details when muscles are provided as a Set")
  void toExerciseDetailsDto_setOfMuscles_returnsMappedDetailsDto() {
    // given
    Exercise entity = exercise(5L, "Pull-up", "Vertical pulling exercise");
    Muscle lats = muscle(13L, "Latissimus Dorsi", PushPull.PULL, UpperLower.UPPER);
    Set<ExerciseMuscle> muscles =
        Set.of(exerciseMuscle(lats, MuscleRole.PRIMARY, EngagementType.DYNAMIC));

    // when
    ExerciseDetailsDto result = ExerciseMapper.toExerciseDetailsDto(entity, muscles);

    // then
    assertThat(result).isNotNull();
    assertThat(result.movementCategory()).isEqualTo(PushPull.PULL);
    assertThat(result.muscles())
        .containsExactly(
            new ExerciseMuscleDto(
                13L, "Latissimus Dorsi", MuscleRole.PRIMARY, EngagementType.DYNAMIC));
  }

  @ParameterizedTest
  @EnumSource(PushPull.class)
  @DisplayName("Should map summary dto with resolved category for single primary muscle")
  void toExerciseSummaryDto_singlePrimaryMuscle_returnsSummaryWithCategory(PushPull category) {
    // given
    Exercise entity = exercise(6L, "Test Exercise", "Description", Difficulty.INTERMEDIATE);
    Muscle primary = muscle(14L, "Primary Muscle", category, UpperLower.UPPER);
    List<ExerciseMuscle> muscles =
        List.of(exerciseMuscle(primary, MuscleRole.PRIMARY, EngagementType.DYNAMIC));

    // when
    ExerciseSummaryDto result = ExerciseMapper.toExerciseSummaryDto(entity, muscles);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(6L);
    assertThat(result.name()).isEqualTo("Test Exercise");
    assertThat(result.difficulty()).isEqualTo(Difficulty.INTERMEDIATE);
    assertThat(result.movementCategory()).isEqualTo(category);
  }

  @Test
  @DisplayName("Should map summary dto with null category when muscles is null")
  void toExerciseSummaryDto_nullMuscles_returnsSummaryWithNullCategory() {
    // given
    Exercise entity = exercise(7L, "Dip", "Parallel bar dip");

    // when
    ExerciseSummaryDto result = ExerciseMapper.toExerciseSummaryDto(entity, null);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(7L);
    assertThat(result.name()).isEqualTo("Dip");
    assertThat(result.difficulty()).isNull();
    assertThat(result.movementCategory()).isNull();
  }

  @Test
  @DisplayName("Should map summary dto with null category when primary categories conflict")
  void toExerciseSummaryDto_conflictingPrimaryMuscles_returnsSummaryWithNullCategory() {
    // given
    Exercise entity = exercise(8L, "Burpee", "Full body exercise");
    Muscle pushMuscle = muscle(15L, "Pectoralis Major", PushPull.PUSH, UpperLower.UPPER);
    Muscle pullMuscle = muscle(16L, "Latissimus Dorsi", PushPull.PULL, UpperLower.UPPER);
    List<ExerciseMuscle> muscles =
        List.of(
            exerciseMuscle(pushMuscle, MuscleRole.PRIMARY, EngagementType.DYNAMIC),
            exerciseMuscle(pullMuscle, MuscleRole.PRIMARY, EngagementType.DYNAMIC));

    // when
    ExerciseSummaryDto result = ExerciseMapper.toExerciseSummaryDto(entity, muscles);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(8L);
    assertThat(result.name()).isEqualTo("Burpee");
    assertThat(result.movementCategory()).isNull();
  }

  @ParameterizedTest
  @EnumSource(PushPull.class)
  @DisplayName("Should map progression node dto with resolved category for single primary muscle")
  void toProgressionNodeDto_singlePrimaryMuscle_returnsNodeWithCategory(PushPull category) {
    // given
    Exercise entity = exercise(9L, "Planche Lean", "Isometric lean", Difficulty.ADVANCED);
    Muscle primary = muscle(17L, "Anterior Deltoid", category, UpperLower.UPPER);
    List<ExerciseMuscle> muscles =
        List.of(exerciseMuscle(primary, MuscleRole.PRIMARY, EngagementType.ISOMETRIC));

    // when
    ProgressionNodeDto result = ExerciseMapper.toProgressionNodeDto(entity, muscles);

    // then
    assertThat(result).isNotNull();
    assertThat(result.exerciseId()).isEqualTo(9L);
    assertThat(result.name()).isEqualTo("Planche Lean");
    assertThat(result.difficulty()).isEqualTo(Difficulty.ADVANCED);
    assertThat(result.movementCategory()).isEqualTo(category);
  }

  @Test
  @DisplayName("Should map progression node dto with null category when muscles is null")
  void toProgressionNodeDto_nullMuscles_returnsNodeWithNullCategory() {
    // given
    Exercise entity = exercise(10L, "Front Lever", "Horizontal pull hold");

    // when
    ProgressionNodeDto result = ExerciseMapper.toProgressionNodeDto(entity, null);

    // then
    assertThat(result).isNotNull();
    assertThat(result.exerciseId()).isEqualTo(10L);
    assertThat(result.name()).isEqualTo("Front Lever");
    assertThat(result.difficulty()).isNull();
    assertThat(result.movementCategory()).isNull();
  }

  @ParameterizedTest
  @EnumSource(Difficulty.class)
  @DisplayName("Should map all Difficulty enum values across exercise and progression DTOs")
  void mappers_allDifficultyValues_areMappedCorrectly(Difficulty difficulty) {
    // given
    Exercise entity = exercise(42L, "Skill", "Skill description", difficulty);

    // when
    ExerciseDetailsDto details = ExerciseMapper.toExerciseDetailsDto(entity, List.of());
    ExerciseSummaryDto summary = ExerciseMapper.toExerciseSummaryDto(entity, List.of());
    ProgressionNodeDto node = ExerciseMapper.toProgressionNodeDto(entity, List.of());

    // then
    assertThat(details.difficulty()).isEqualTo(difficulty);
    assertThat(summary.difficulty()).isEqualTo(difficulty);
    assertThat(node.difficulty()).isEqualTo(difficulty);
  }

  @Test
  @DisplayName("Should map progression edge dto with parent and child exercise ids")
  void toProgressionEdgeDto_validProgression_returnsParentAndExerciseIds() {
    // given
    Exercise parent = exercise(1L, "Incline Push-up", "Easier variation");
    Exercise child = exercise(2L, "Push-up", "Standard variation");
    ExerciseProgression entity = progression(100L, parent, child);

    // when
    ProgressionEdgeDto result = ExerciseMapper.toProgressionEdgeDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.parentExerciseId()).isEqualTo(1L);
    assertThat(result.exerciseId()).isEqualTo(2L);
  }

  @Test
  @DisplayName("Should map progression graph dto with nodes and edges when both are provided")
  void toProgressionGraphDto_validNodesAndProgressions_returnsMappedGraph() {
    // given
    ProgressionNodeDto node1 =
        new ProgressionNodeDto(1L, "Incline Push-up", Difficulty.FOUNDATION, PushPull.PUSH);
    ProgressionNodeDto node2 =
        new ProgressionNodeDto(2L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH);
    ProgressionNodeDto node3 =
        new ProgressionNodeDto(3L, "Diamond Push-up", Difficulty.INTERMEDIATE, PushPull.PUSH);
    List<ProgressionNodeDto> nodes = List.of(node1, node2, node3);

    Exercise ex1 = exercise(1L, "Incline Push-up", null);
    Exercise ex2 = exercise(2L, "Push-up", null);
    Exercise ex3 = exercise(3L, "Diamond Push-up", null);
    List<ExerciseProgression> progressions =
        List.of(progression(101L, ex1, ex2), progression(102L, ex2, ex3));

    // when
    ProgressionGraphDto result = ExerciseMapper.toProgressionGraphDto(nodes, progressions);

    // then
    assertThat(result).isNotNull();
    assertThat(result.nodes()).containsExactly(node1, node2, node3);
    assertThat(result.edges())
        .containsExactly(new ProgressionEdgeDto(1L, 2L), new ProgressionEdgeDto(2L, 3L));
  }

  @Test
  @DisplayName("Should return empty nodes and edges lists when both inputs are null")
  void toProgressionGraphDto_nullNodesAndNullProgressions_returnsEmptyLists() {
    // given
    List<ProgressionNodeDto> nodes = null;
    List<ExerciseProgression> progressions = null;

    // when
    ProgressionGraphDto result = ExerciseMapper.toProgressionGraphDto(nodes, progressions);

    // then
    assertThat(result).isNotNull();
    assertThat(result.nodes()).isEmpty();
    assertThat(result.edges()).isEmpty();
  }

  @Test
  @DisplayName("Should preserve nodes and return empty edges when progressions is null")
  void toProgressionGraphDto_validNodesAndNullProgressions_returnsNodesAndEmptyEdges() {
    // given
    ProgressionNodeDto node =
        new ProgressionNodeDto(1L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH);
    List<ProgressionNodeDto> nodes = List.of(node);

    // when
    ProgressionGraphDto result = ExerciseMapper.toProgressionGraphDto(nodes, null);

    // then
    assertThat(result).isNotNull();
    assertThat(result.nodes()).containsExactly(node);
    assertThat(result.edges()).isEmpty();
  }

  @Test
  @DisplayName("Should return empty nodes and mapped edges when nodes is null")
  void toProgressionGraphDto_nullNodesAndValidProgressions_returnsEmptyNodesAndMappedEdges() {
    // given
    Exercise parent = exercise(1L, "Tuck Front Lever", null);
    Exercise child = exercise(2L, "Advanced Tuck Front Lever", null);
    List<ExerciseProgression> progressions = List.of(progression(103L, parent, child));

    // when
    ProgressionGraphDto result = ExerciseMapper.toProgressionGraphDto(null, progressions);

    // then
    assertThat(result).isNotNull();
    assertThat(result.nodes()).isEmpty();
    assertThat(result.edges()).containsExactly(new ProgressionEdgeDto(1L, 2L));
  }

  @Test
  @DisplayName("Should map progression graph dto when progressions are provided as a Set")
  void toProgressionGraphDto_setOfProgressions_returnsMappedGraph() {
    // given
    ProgressionNodeDto node1 =
        new ProgressionNodeDto(1L, "Pull-up", Difficulty.INTERMEDIATE, PushPull.PULL);
    ProgressionNodeDto node2 =
        new ProgressionNodeDto(2L, "Weighted Pull-up", Difficulty.ADVANCED, PushPull.PULL);
    Exercise parent = exercise(1L, "Pull-up", null);
    Exercise child = exercise(2L, "Weighted Pull-up", null);
    Set<ExerciseProgression> progressions = Set.of(progression(104L, parent, child));

    // when
    ProgressionGraphDto result =
        ExerciseMapper.toProgressionGraphDto(List.of(node1, node2), progressions);

    // then
    assertThat(result).isNotNull();
    assertThat(result.nodes()).containsExactly(node1, node2);
    assertThat(result.edges()).containsExactly(new ProgressionEdgeDto(1L, 2L));
  }

  @Test
  @DisplayName("Should have a private constructor")
  void constructor_isPrivate() throws Exception {
    // given
    Constructor<ExerciseMapper> ctor = ExerciseMapper.class.getDeclaredConstructor();

    // when
    boolean isPrivate = Modifier.isPrivate(ctor.getModifiers());
    ctor.setAccessible(true);
    ExerciseMapper instance = ctor.newInstance();

    // then
    assertThat(isPrivate).isTrue();
    assertThat(instance).isNotNull();
  }
}
