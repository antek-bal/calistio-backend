package app.calistio.backend.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.calistio.backend.entity.AppUser;
import app.calistio.backend.repository.UserRepository;
import app.calistio.backend.service.JwtService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private PasswordEncoder passwordEncoder;
  @Autowired private CorsConfigurationSource corsConfigurationSource;
  @Autowired private UserRepository userRepository;
  @Autowired private JwtService jwtService;

  private final List<String> createdUsernames = new ArrayList<>();

  @AfterEach
  void tearDown() {
    for (String username : createdUsernames) {
      userRepository.findByUsername(username).ifPresent(userRepository::delete);
    }
    createdUsernames.clear();
  }

  private AppUser createAndTrackUser(String username, String email, String rawPassword) {
    createdUsernames.add(username);
    AppUser user =
        AppUser.builder()
            .username(username)
            .email(email)
            .password(passwordEncoder.encode(rawPassword))
            .build();
    return userRepository.save(user);
  }

  @Test
  @DisplayName("Should configure BCryptPasswordEncoder bean")
  void passwordEncoder_isBCryptAndMatchesRawPassword() {
    assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
    String hash = passwordEncoder.encode("secret123");
    assertThat(hash).isNotEqualTo("secret123");
    assertThat(passwordEncoder.matches("secret123", hash)).isTrue();
    assertThat(passwordEncoder.matches("wrong", hash)).isFalse();
  }

  @Test
  @DisplayName("Should configure CORS with expected origins, methods, headers, and credentials")
  void corsConfigurationSource_hasExpectedConfiguration() {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/exercises");
    CorsConfiguration config = corsConfigurationSource.getCorsConfiguration(request);

    assertThat(config).isNotNull();
    assertThat(config.getAllowedOrigins())
        .containsExactly("http://localhost:4200", "http://localhost:5173", "http://localhost:3000");
    assertThat(config.getAllowedMethods())
        .containsExactly("GET", "POST", "PUT", "DELETE", "OPTIONS");
    assertThat(config.getAllowedHeaders()).containsExactly("Authorization", "Content-Type");
    assertThat(config.getAllowCredentials()).isTrue();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"http://localhost:4200", "http://localhost:5173", "http://localhost:3000"})
  @DisplayName("Should allow CORS preflight requests from configured origins")
  void corsPreflight_allowedOrigin_returns200WithCorsHeaders(String origin) throws Exception {
    mockMvc
        .perform(
            options("/api/exercises")
                .header("Origin", origin)
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "Authorization"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", origin))
        .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
  }

  @Test
  @DisplayName("Should reject CORS preflight requests from disallowed origin")
  void corsPreflight_disallowedOrigin_returns403WithoutAllowOriginHeader() throws Exception {
    mockMvc
        .perform(
            options("/api/exercises")
                .header("Origin", "http://evil.example.com")
                .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isForbidden())
        .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
  }

  @Test
  @DisplayName("Should allow registration and login without token and keep sessions stateless")
  void authEndpoints_publicAndStateless() throws Exception {
    createdUsernames.add("sec_register_user");

    MvcResult registerResult =
        mockMvc
            .perform(
                post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                          "username": "sec_register_user",
                          "email": "sec_register@example.com",
                          "password": "password123"
                        }
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.user.username").value("sec_register_user"))
            .andReturn();

    assertThat(registerResult.getRequest().getSession(false)).isNull();

    // valid login
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "sec_register_user",
                      "password": "password123"
                    }
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").isNotEmpty())
        .andExpect(jsonPath("$.user.email").value("sec_register@example.com"));

    // wrong password
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "username": "sec_register_user",
                      "password": "wrongPassword123"
                    }
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @ParameterizedTest
  @ValueSource(strings = {"/api/users/me", "/api/exercises", "/api/muscles", "/api/progression"})
  @DisplayName("Should block unauthenticated access to protected /api/** endpoints")
  void protectedEndpoints_withoutToken_returns401(String path) throws Exception {
    mockMvc
        .perform(get(path))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  @DisplayName("Should reject invalid Bearer token on protected endpoint")
  void protectedEndpoint_withInvalidToken_returns401() throws Exception {
    mockMvc
        .perform(get("/api/users/me").header("Authorization", "Bearer invalid.jwt.token"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  @DisplayName("Should reject valid Bearer token when user no longer exists in database")
  void protectedEndpoint_withTokenForMissingUser_returns401() throws Exception {
    AppUser ghostUser =
        AppUser.builder().id(999_999L).username("ghost_user").email("ghost@example.com").build();
    String token = jwtService.generateToken(ghostUser);

    mockMvc
        .perform(get("/api/users/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  @DisplayName("Should allow access to protected endpoints with valid Bearer token")
  void protectedEndpoints_withValidToken_return200() throws Exception {
    AppUser user = createAndTrackUser("sec_auth_user", "sec_auth@example.com", "password123");
    String token = jwtService.generateToken(user);
    String authHeader = "Bearer " + token;

    mockMvc
        .perform(get("/api/users/me").header("Authorization", authHeader))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(user.getId()))
        .andExpect(jsonPath("$.username").value("sec_auth_user"))
        .andExpect(jsonPath("$.email").value("sec_auth@example.com"));

    mockMvc
        .perform(get("/api/exercises").header("Authorization", authHeader))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/api/muscles").header("Authorization", authHeader))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/api/progression").header("Authorization", authHeader))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Should permit non-/api/** paths without authentication")
  void nonApiPath_withoutToken_isNotBlockedBySecurity() throws Exception {
    int statusCode =
        mockMvc.perform(get("/non-existent-public-route")).andReturn().getResponse().getStatus();

    assertThat(statusCode).isNotIn(401, 403);
  }
}
