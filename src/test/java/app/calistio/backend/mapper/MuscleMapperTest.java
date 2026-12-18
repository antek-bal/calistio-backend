package app.calistio.backend.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import app.calistio.backend.dto.muscle.MuscleDto;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MuscleMapperTest {

  private static Muscle muscle(Long id, String name, PushPull pushPull, UpperLower upperLower) {
    return Muscle.builder().id(id).name(name).pushPull(pushPull).upperLower(upperLower).build();
  }

  @Test
  @DisplayName("Should return null when muscle entity is null")
  void toMuscleDto_nullEntity_returnsNull() {
    // given
    Muscle entity = null;

    // when
    MuscleDto result = MuscleMapper.toMuscleDto(entity);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should map all fields when muscle entity is valid")
  void toMuscleDto_validEntity_returnsMappedDto() {
    // given
    Muscle entity = muscle(1L, "Pectoralis Major", PushPull.PUSH, UpperLower.UPPER);

    // when
    MuscleDto result = MuscleMapper.toMuscleDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.name()).isEqualTo("Pectoralis Major");
    assertThat(result.pushPull()).isEqualTo(PushPull.PUSH);
    assertThat(result.upperLower()).isEqualTo(UpperLower.UPPER);
  }

  @Test
  @DisplayName("Should map null fields when muscle entity has empty attributes")
  void toMuscleDto_entityWithNullFields_mapsNullFields() {
    // given
    Muscle entity = new Muscle();

    // when
    MuscleDto result = MuscleMapper.toMuscleDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isNull();
    assertThat(result.name()).isNull();
    assertThat(result.pushPull()).isNull();
    assertThat(result.upperLower()).isNull();
  }

  @ParameterizedTest
  @EnumSource(PushPull.class)
  @DisplayName("Should preserve every PushPull value when mapping to MuscleDto")
  void toMuscleDto_allPushPullValues_preservesPushPull(PushPull pushPull) {
    // given
    Muscle entity = muscle(2L, "Test Muscle", pushPull, UpperLower.CORE);

    // when
    MuscleDto result = MuscleMapper.toMuscleDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.pushPull()).isEqualTo(pushPull);
  }

  @ParameterizedTest
  @EnumSource(UpperLower.class)
  @DisplayName("Should preserve every UpperLower value when mapping to MuscleDto")
  void toMuscleDto_allUpperLowerValues_preservesUpperLower(UpperLower upperLower) {
    // given
    Muscle entity = muscle(3L, "Test Muscle", PushPull.PULL, upperLower);

    // when
    MuscleDto result = MuscleMapper.toMuscleDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.upperLower()).isEqualTo(upperLower);
  }

  @Test
  @DisplayName("Should have a private constructor")
  void constructor_isPrivate() throws Exception {
    // given
    Constructor<MuscleMapper> ctor = MuscleMapper.class.getDeclaredConstructor();

    // when
    boolean isPrivate = Modifier.isPrivate(ctor.getModifiers());
    ctor.setAccessible(true);
    MuscleMapper instance = ctor.newInstance();

    // then
    assertThat(isPrivate).isTrue();
    assertThat(instance).isNotNull();
  }
}
