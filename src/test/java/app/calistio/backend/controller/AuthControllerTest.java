package app.calistio.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.calistio.backend.dto.user.LoginRequestDto;
import app.calistio.backend.dto.user.LoginResponseDto;
import app.calistio.backend.dto.user.RegistrationRequestDto;
import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.exception.BadCredentialsException;
import app.calistio.backend.exception.ConflictException;
import app.calistio.backend.exception.GlobalExceptionHandler;
import app.calistio.backend.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

  @Mock private AuthService authService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();

    mockMvc =
        MockMvcBuilders.standaloneSetup(new AuthController(authService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
            .build();
  }

  @Test
  @DisplayName("Should return 201 Created with token and profile on valid registration")
  void register_validRequest_returns201() throws Exception {
    // given
    RegistrationRequestDto expected =
        new RegistrationRequestDto("john_doe", "john@example.com", "password123");
    LoginResponseDto response =
        new LoginResponseDto(
            "jwt-token", "Bearer", new UserProfileDto(1L, "john_doe", "john@example.com"));
    when(authService.register(expected)).thenReturn(response);

    // when / then
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "john_doe",
                      "email": "john@example.com",
                      "password": "password123"
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.accessToken").value("jwt-token"))
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(jsonPath("$.user.id").value(1))
        .andExpect(jsonPath("$.user.username").value("john_doe"))
        .andExpect(jsonPath("$.user.email").value("john@example.com"));

    verify(authService).register(expected);
  }

  @Test
  @DisplayName("Should accept minimum and maximum boundary lengths for username and password")
  void register_boundaryLengths_returns201() throws Exception {
    // given
    String maxUsername = "a".repeat(30);
    String maxPassword = "p".repeat(64);
    LoginResponseDto response =
        new LoginResponseDto("tok", "Bearer", new UserProfileDto(2L, "a", "a@b.co"));
    when(authService.register(any(RegistrationRequestDto.class))).thenReturn(response);

    // min lengths: username=1, password=8
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "a",
                      "email": "a@b.co",
                      "password": "password"
                    }
                    """))
        .andExpect(status().isCreated());

    // max lengths: username=30, password=64
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "%s",
                      "email": "max@example.com",
                      "password": "%s"
                    }
                    """
                        .formatted(maxUsername, maxPassword)))
        .andExpect(status().isCreated());
  }

  @Test
  @DisplayName("Should return 400 when registration fields are blank or invalid")
  void register_allFieldsInvalid_returns400WithAllValidationErrors() throws Exception {
    // when / then
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "   ",
                      "email": "invalid-email",
                      "password": "short"
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.validationErrors.username").exists())
        .andExpect(jsonPath("$.validationErrors.email").exists())
        .andExpect(jsonPath("$.validationErrors.password").exists());

    verifyNoInteractions(authService);
  }

  @Test
  @DisplayName(
      "Should return 400 when registration username exceeds 30 chars or password exceeds 64")
  void register_fieldsExceedMaxLength_returns400() throws Exception {
    // given
    String tooLongUsername = "u".repeat(31);
    String tooLongPassword = "p".repeat(65);

    // when / then
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "%s",
                      "email": "valid@example.com",
                      "password": "%s"
                    }
                    """
                        .formatted(tooLongUsername, tooLongPassword)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.validationErrors.username").exists())
        .andExpect(jsonPath("$.validationErrors.password").exists());

    verifyNoInteractions(authService);
  }

  @Test
  @DisplayName("Should return 400 when registration email and password are blank")
  void register_blankEmailAndPassword_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "valid_user",
                      "email": "",
                      "password": ""
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.validationErrors.email").exists())
        .andExpect(jsonPath("$.validationErrors.password").exists());

    verifyNoInteractions(authService);
  }

  @Test
  @DisplayName("Should return 409 Conflict when authService throws ConflictException")
  void register_conflict_returns409() throws Exception {
    // given
    when(authService.register(any(RegistrationRequestDto.class)))
        .thenThrow(new ConflictException("Email is already registered"));

    // when / then
    mockMvc
        .perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "john_doe",
                      "email": "john@example.com",
                      "password": "password123"
                    }
                    """))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.message").value("Email is already registered"));
  }

  @Test
  @DisplayName("Should return 200 OK with token and profile on valid login")
  void login_validRequest_returns200() throws Exception {
    // given
    LoginRequestDto expected = new LoginRequestDto("john_doe", "password123");
    LoginResponseDto response =
        new LoginResponseDto(
            "login-jwt", "Bearer", new UserProfileDto(1L, "john_doe", "john@example.com"));
    when(authService.login(expected)).thenReturn(response);

    // when / then
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "john_doe",
                      "password": "password123"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").value("login-jwt"))
        .andExpect(jsonPath("$.tokenType").value("Bearer"))
        .andExpect(jsonPath("$.user.id").value(1))
        .andExpect(jsonPath("$.user.username").value("john_doe"))
        .andExpect(jsonPath("$.user.email").value("john@example.com"));

    verify(authService).login(expected);
  }

  @Test
  @DisplayName("Should return 400 when login username or password is blank")
  void login_blankFields_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": " ",
                      "password": ""
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.validationErrors.username").exists())
        .andExpect(jsonPath("$.validationErrors.password").exists());

    verifyNoInteractions(authService);
  }

  @Test
  @DisplayName("Should return 401 Unauthorized when authService throws BadCredentialsException")
  void login_badCredentials_returns401() throws Exception {
    // given
    when(authService.login(any(LoginRequestDto.class)))
        .thenThrow(new BadCredentialsException("Invalid username or password"));

    // when / then
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "john_doe",
                      "password": "wrongPassword"
                    }
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.message").value("Invalid username or password"));
  }
}
