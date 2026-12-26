package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import app.calistio.backend.dto.user.LoginRequestDto;
import app.calistio.backend.dto.user.LoginResponseDto;
import app.calistio.backend.dto.user.RegistrationRequestDto;
import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.entity.AppUser;
import app.calistio.backend.exception.BadCredentialsException;
import app.calistio.backend.exception.ConflictException;
import app.calistio.backend.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private PasswordEncoder passwordEncoder;
  @Mock private JwtService jwtService;

  @InjectMocks private AuthService authService;

  @Test
  @DisplayName("Should encode password, save user, and return JWT on valid registration")
  void register_validRequest_encodesPasswordSavesUserAndReturnsToken() {
    // given
    RegistrationRequestDto request =
        new RegistrationRequestDto("new_user", "new@example.com", "plainPassword123");
    AppUser savedUser =
        AppUser.builder()
            .id(10L)
            .username("new_user")
            .email("new@example.com")
            .password("bcrypt-hash")
            .build();

    when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
    when(userRepository.existsByUsername("new_user")).thenReturn(false);
    when(passwordEncoder.encode("plainPassword123")).thenReturn("bcrypt-hash");
    when(userRepository.save(any(AppUser.class))).thenReturn(savedUser);
    when(jwtService.generateToken(savedUser)).thenReturn("jwt-token");

    // when
    LoginResponseDto response = authService.register(request);

    // then
    ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
    verify(userRepository).save(userCaptor.capture());
    AppUser capturedUser = userCaptor.getValue();
    assertThat(capturedUser.getUsername()).isEqualTo("new_user");
    assertThat(capturedUser.getEmail()).isEqualTo("new@example.com");
    assertThat(capturedUser.getPassword())
        .isEqualTo("bcrypt-hash")
        .isNotEqualTo("plainPassword123");

    assertThat(response)
        .isEqualTo(
            new LoginResponseDto(
                "jwt-token", "Bearer", new UserProfileDto(10L, "new_user", "new@example.com")));
  }

  @Test
  @DisplayName("Should throw ConflictException when email is already registered")
  void register_duplicateEmail_throwsConflictException() {
    // given
    RegistrationRequestDto request =
        new RegistrationRequestDto("new_user", "taken@example.com", "plainPassword123");
    when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

    // when / then
    assertThatThrownBy(() -> authService.register(request))
        .isInstanceOf(ConflictException.class)
        .hasMessage("Email is already registered");

    verify(userRepository, never()).existsByUsername(any());
    verify(userRepository, never()).save(any());
    verifyNoInteractions(passwordEncoder, jwtService);
  }

  @Test
  @DisplayName("Should throw ConflictException when username is already taken")
  void register_duplicateUsername_throwsConflictException() {
    // given
    RegistrationRequestDto request =
        new RegistrationRequestDto("taken_user", "new@example.com", "plainPassword123");
    when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
    when(userRepository.existsByUsername("taken_user")).thenReturn(true);

    // when / then
    assertThatThrownBy(() -> authService.register(request))
        .isInstanceOf(ConflictException.class)
        .hasMessage("Username is already taken");

    verify(userRepository, never()).save(any());
    verifyNoInteractions(passwordEncoder, jwtService);
  }

  @Test
  @DisplayName("Should return LoginResponseDto with JWT when credentials are valid")
  void login_validCredentials_returnsTokenAndProfile() {
    // given
    LoginRequestDto request = new LoginRequestDto("john_doe", "secret123");
    AppUser user =
        AppUser.builder()
            .id(5L)
            .username("john_doe")
            .email("john@example.com")
            .password("encoded-secret")
            .build();

    when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("secret123", "encoded-secret")).thenReturn(true);
    when(jwtService.generateToken(user)).thenReturn("login-jwt-token");

    // when
    LoginResponseDto response = authService.login(request);

    // then
    assertThat(response)
        .isEqualTo(
            new LoginResponseDto(
                "login-jwt-token",
                "Bearer",
                new UserProfileDto(5L, "john_doe", "john@example.com")));
  }

  @Test
  @DisplayName("Should throw BadCredentialsException when username is not found")
  void login_unknownUsername_throwsBadCredentialsException() {
    // given
    LoginRequestDto request = new LoginRequestDto("unknown_user", "secret123");
    when(userRepository.findByUsername("unknown_user")).thenReturn(Optional.empty());

    // when / then
    assertThatThrownBy(() -> authService.login(request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessage("Invalid username or password");

    verifyNoInteractions(passwordEncoder, jwtService);
  }

  @Test
  @DisplayName("Should throw BadCredentialsException when password does not match")
  void login_wrongPassword_throwsBadCredentialsException() {
    // given
    LoginRequestDto request = new LoginRequestDto("john_doe", "wrongPassword");
    AppUser user =
        AppUser.builder()
            .id(5L)
            .username("john_doe")
            .email("john@example.com")
            .password("encoded-secret")
            .build();

    when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("wrongPassword", "encoded-secret")).thenReturn(false);

    // when / then
    assertThatThrownBy(() -> authService.login(request))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessage("Invalid username or password");

    verifyNoInteractions(jwtService);
  }
}
