package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MovementCategoryResolverTest {

  private static ExerciseMuscle em(MuscleRole role, PushPull pp) {
    Muscle muscle = Muscle.builder().pushPull(pp).build();
    ExerciseMuscle exerciseMuscle = new ExerciseMuscle();
    exerciseMuscle.setMuscleRole(role);
    exerciseMuscle.setMuscle(muscle);
    return exerciseMuscle;
  }

  @Test
  @DisplayName("Should return null when exerciseMuscles is null")
  void resolve_nullCollection_returnsNull() {
    // given
    Collection<ExerciseMuscle> exerciseMuscles = null;

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should return null when exerciseMuscles is empty")
  void resolve_emptyCollection_returnsNull() {
    // given
    Collection<ExerciseMuscle> exerciseMuscles = List.of();

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @ParameterizedTest
  @EnumSource(PushPull.class)
  @DisplayName("Should return category when there is a single primary muscle")
  void resolve_singlePrimaryMuscle_returnsItsCategory(PushPull category) {
    // given
    List<ExerciseMuscle> exerciseMuscles = List.of(em(MuscleRole.PRIMARY, category));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isEqualTo(category);
  }

  @Test
  @DisplayName("Should return category when multiple primary muscles share the same category")
  void resolve_multiplePrimaryMusclesSameCategory_returnsSharedCategory() {
    // given
    List<ExerciseMuscle> exerciseMuscles =
        List.of(em(MuscleRole.PRIMARY, PushPull.PUSH), em(MuscleRole.PRIMARY, PushPull.PUSH));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isEqualTo(PushPull.PUSH);
  }

  @Test
  @DisplayName("Should return null when primary muscles have two different categories")
  void resolve_multiplePrimaryMusclesDifferentCategories_returnsNull() {
    // given
    List<ExerciseMuscle> exerciseMuscles =
        List.of(em(MuscleRole.PRIMARY, PushPull.PUSH), em(MuscleRole.PRIMARY, PushPull.PULL));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should return null when primary muscles span all three categories")
  void resolve_primaryMusclesAllCategories_returnsNull() {
    // given
    List<ExerciseMuscle> exerciseMuscles =
        List.of(
            em(MuscleRole.PRIMARY, PushPull.PUSH),
            em(MuscleRole.PRIMARY, PushPull.PULL),
            em(MuscleRole.PRIMARY, PushPull.CORE));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should return null when there are only secondary and stabilizer muscles")
  void resolve_onlyNonPrimaryMuscles_returnsNull() {
    // given
    List<ExerciseMuscle> exerciseMuscles =
        List.of(em(MuscleRole.SECONDARY, PushPull.PUSH), em(MuscleRole.STABILIZER, PushPull.CORE));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName(
      "Should ignore secondary and stabilizer muscles when resolving single primary category")
  void resolve_primaryWithSecondaryAndStabilizer_ignoresNonPrimary() {
    // given
    List<ExerciseMuscle> exerciseMuscles =
        List.of(
            em(MuscleRole.PRIMARY, PushPull.PULL),
            em(MuscleRole.SECONDARY, PushPull.PUSH),
            em(MuscleRole.STABILIZER, PushPull.CORE));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isEqualTo(PushPull.PULL);
  }

  @Test
  @DisplayName("Should work with non-List collections such as Set")
  void resolve_setCollection_returnsCategory() {
    // given
    Set<ExerciseMuscle> exerciseMuscles = Set.of(em(MuscleRole.PRIMARY, PushPull.CORE));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isEqualTo(PushPull.CORE);
  }

  @Test
  @DisplayName("Should return null when collection contains only null elements")
  void resolve_onlyNullElements_returnsNull() {
    // given
    Collection<ExerciseMuscle> exerciseMuscles = Collections.singletonList(null);

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should ignore null elements when resolving a valid primary muscle")
  void resolve_nullElementWithValidPrimary_ignoresNullAndReturnsCategory() {
    // given
    List<ExerciseMuscle> exerciseMuscles =
        Arrays.asList(null, em(MuscleRole.PRIMARY, PushPull.PUSH));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isEqualTo(PushPull.PUSH);
  }

  @Test
  @DisplayName("Should ignore ExerciseMuscle with null muscleRole")
  void resolve_nullMuscleRole_returnsNull() {
    // given
    List<ExerciseMuscle> exerciseMuscles = List.of(em(null, PushPull.PUSH));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should ignore primary ExerciseMuscle with null muscle")
  void resolve_primaryWithNullMuscle_returnsNull() {
    // given
    ExerciseMuscle exerciseMuscle = new ExerciseMuscle();
    exerciseMuscle.setMuscleRole(MuscleRole.PRIMARY);
    exerciseMuscle.setMuscle(null);
    List<ExerciseMuscle> exerciseMuscles = List.of(exerciseMuscle);

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should ignore primary ExerciseMuscle whose muscle has null pushPull")
  void resolve_primaryWithNullPushPull_returnsNull() {
    // given
    List<ExerciseMuscle> exerciseMuscles = List.of(em(MuscleRole.PRIMARY, null));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should ignore mixed invalid entries and return single valid primary category")
  void resolve_mixedInvalidEntriesWithValidPrimary_returnsValidCategory() {
    // given
    ExerciseMuscle nullMuscle = new ExerciseMuscle();
    nullMuscle.setMuscleRole(MuscleRole.PRIMARY);
    nullMuscle.setMuscle(null);

    List<ExerciseMuscle> exerciseMuscles =
        Arrays.asList(
            null,
            nullMuscle,
            em(MuscleRole.PRIMARY, null),
            em(null, PushPull.PUSH),
            em(MuscleRole.PRIMARY, PushPull.CORE));

    // when
    PushPull result = MovementCategoryResolver.resolve(exerciseMuscles);

    // then
    assertThat(result).isEqualTo(PushPull.CORE);
  }

  @Test
  @DisplayName("Should have a private constructor")
  void constructor_isPrivate() throws Exception {
    // given
    Constructor<MovementCategoryResolver> ctor =
        MovementCategoryResolver.class.getDeclaredConstructor();

    // when
    boolean isPrivate = Modifier.isPrivate(ctor.getModifiers());
    ctor.setAccessible(true);
    MovementCategoryResolver instance = ctor.newInstance();

    // then
    assertThat(isPrivate).isTrue();
    assertThat(instance).isNotNull();
  }
}
