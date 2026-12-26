package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.entity.AppUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserServiceTest {

  private final UserService userService = new UserService();

  @Test
  @DisplayName("Should return mapped UserProfileDto when user is valid")
  void profile_validUser_returnsUserProfileDto() {
    // given
    AppUser user =
        AppUser.builder()
            .id(1L)
            .username("john_doe")
            .email("john@example.com")
            .password("encoded-password")
            .build();

    // when
    UserProfileDto result = userService.profile(user);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.username()).isEqualTo("john_doe");
    assertThat(result.email()).isEqualTo("john@example.com");
  }

  @Test
  @DisplayName("Should map null fields when user has empty attributes")
  void profile_userWithNullFields_returnsDtoWithNullFields() {
    // given
    AppUser user = new AppUser();

    // when
    UserProfileDto result = userService.profile(user);

    // then
    assertThat(result).isNotNull();
    assertThat(result.id()).isNull();
    assertThat(result.username()).isNull();
    assertThat(result.email()).isNull();
  }

  @Test
  @DisplayName("Should throw NullPointerException when user is null")
  void profile_nullUser_throwsNullPointerException() {
    // given
    AppUser user = null;

    // when / then
    assertThatThrownBy(() -> userService.profile(user)).isInstanceOf(NullPointerException.class);
  }
}
