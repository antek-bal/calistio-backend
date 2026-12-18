package app.calistio.backend.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.dto.user.UserPublicDto;
import app.calistio.backend.dto.user.UserRegistrationRequestDto;
import app.calistio.backend.entity.AppUser;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserMapperTest {

  private static AppUser appUser(Long id, String username, String email, String password) {
    return AppUser.builder().id(id).username(username).email(email).password(password).build();
  }

  @Test
  @DisplayName("Should return null when user entity is null for profile mapping")
  void toProfileDto_nullEntity_returnsNull() {
    // given
    AppUser entity = null;

    // when
    UserProfileDto result = UserMapper.toProfileDto(entity);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should map id, username and email when user entity is valid for profile mapping")
  void toProfileDto_validEntity_returnsProfileDto() {
    // given
    AppUser entity = appUser(1L, "john_doe", "john@example.com", "hashedPassword");

    // when
    UserProfileDto result = UserMapper.toProfileDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.username()).isEqualTo("john_doe");
    assertThat(result.email()).isEqualTo("john@example.com");
  }

  @Test
  @DisplayName("Should map null fields when user entity has empty attributes for profile mapping")
  void toProfileDto_entityWithNullFields_mapsNullFields() {
    // given
    AppUser entity = new AppUser();

    // when
    UserProfileDto result = UserMapper.toProfileDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isNull();
    assertThat(result.username()).isNull();
    assertThat(result.email()).isNull();
  }

  @Test
  @DisplayName("Should return null when user entity is null for public mapping")
  void toPublicDto_nullEntity_returnsNull() {
    // given
    AppUser entity = null;

    // when
    UserPublicDto result = UserMapper.toPublicDto(entity);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should map id and username when user entity is valid for public mapping")
  void toPublicDto_validEntity_returnsPublicDto() {
    // given
    AppUser entity = appUser(2L, "jane_doe", "jane@example.com", "hashedPassword");

    // when
    UserPublicDto result = UserMapper.toPublicDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(2L);
    assertThat(result.username()).isEqualTo("jane_doe");
  }

  @Test
  @DisplayName("Should map null fields when user entity has empty attributes for public mapping")
  void toPublicDto_entityWithNullFields_mapsNullFields() {
    // given
    AppUser entity = new AppUser();

    // when
    UserPublicDto result = UserMapper.toPublicDto(entity);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isNull();
    assertThat(result.username()).isNull();
  }

  @Test
  @DisplayName("Should return null when registration request dto is null")
  void toEntity_nullDto_returnsNull() {
    // given
    UserRegistrationRequestDto dto = null;

    // when
    AppUser result = UserMapper.toEntity(dto);

    // then
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("Should map only username and email when registration request dto is valid")
  void toEntity_validDto_mapsUsernameAndEmailOnly() {
    // given
    UserRegistrationRequestDto dto =
        new UserRegistrationRequestDto("john_doe", "john@example.com", "secretPassword123");

    // when
    AppUser result = UserMapper.toEntity(dto);

    // then
    assertThat(result).isNotNull();
    assertThat(result.getUsername()).isEqualTo("john_doe");
    assertThat(result.getEmail()).isEqualTo("john@example.com");
    assertThat(result.getId()).isNull();
    assertThat(result.getPassword()).isNull();
  }

  @Test
  @DisplayName("Should have a private constructor")
  void constructor_isPrivate() throws Exception {
    // given
    Constructor<UserMapper> ctor = UserMapper.class.getDeclaredConstructor();

    // when
    boolean isPrivate = Modifier.isPrivate(ctor.getModifiers());
    ctor.setAccessible(true);
    UserMapper instance = ctor.newInstance();

    // then
    assertThat(isPrivate).isTrue();
    assertThat(instance).isNotNull();
  }
}
