package app.calistio.backend.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.calistio.backend.dto.error.ErrorResponse;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler handler;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    handler = new GlobalExceptionHandler();
    mockMvc =
        MockMvcBuilders.standaloneSetup(new FailingController())
            .setControllerAdvice(handler)
            .build();
  }

  @Test
  @DisplayName("Should return 404 Not Found for ResourceNotFoundException")
  void handleNotFound_returns404() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleNotFound(new ResourceNotFoundException("Exercise not found"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(404);
    assertThat(response.getBody().error()).isEqualTo("Not Found");
    assertThat(response.getBody().message()).isEqualTo("Exercise not found");
    assertThat(response.getBody().timestamp()).isNotNull();
    assertThat(response.getBody().validationErrors()).isNull();
  }

  @Test
  @DisplayName("Should return 409 Conflict for ConflictException")
  void handleConflict_returns409() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleConflict(new ConflictException("Email exists"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(409);
    assertThat(response.getBody().error()).isEqualTo("Conflict");
    assertThat(response.getBody().message()).isEqualTo("Email exists");
    assertThat(response.getBody().timestamp()).isNotNull();
    assertThat(response.getBody().validationErrors()).isNull();
  }

  @Test
  @DisplayName("Should return 400 Bad Request for BadRequestException")
  void handleBadRequest_returns400() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleBadRequest(new BadRequestException("Invalid input"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(400);
    assertThat(response.getBody().error()).isEqualTo("Bad Request");
    assertThat(response.getBody().message()).isEqualTo("Invalid input");
    assertThat(response.getBody().validationErrors()).isNull();
  }

  @Test
  @DisplayName("Should handle null exception message without throwing NullPointerException")
  void handleBadRequest_nullMessage_returns400WithNullMessage() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleBadRequest(new BadRequestException(null));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isNull();
  }

  @Test
  @DisplayName("Should return 403 Forbidden for ForbiddenException")
  void handleForbidden_forbiddenException_returns403() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleForbidden(new ForbiddenException("Access forbidden"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(403);
    assertThat(response.getBody().error()).isEqualTo("Forbidden");
    assertThat(response.getBody().message()).isEqualTo("Access forbidden");
  }

  @Test
  @DisplayName("Should return 403 Forbidden for AccessDeniedException")
  void handleForbidden_accessDeniedException_returns403() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleForbidden(new AccessDeniedException("Denied"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(403);
    assertThat(response.getBody().error()).isEqualTo("Forbidden");
    assertThat(response.getBody().message()).isEqualTo("Denied");
  }

  @Test
  @DisplayName("Should return 401 Unauthorized for BadCredentialsException")
  void handleBadCredentials_returns401() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleBadCredentials(new BadCredentialsException("Invalid credentials"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(401);
    assertThat(response.getBody().error()).isEqualTo("Unauthorized");
    assertThat(response.getBody().message()).isEqualTo("Invalid credentials");
  }

  @Test
  @DisplayName("Should return 400 with field errors map for MethodArgumentNotValidException")
  void handleValidation_multipleFieldErrors_returns400WithErrorsMap() throws Exception {
    // given
    BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
    bindingResult.addError(new FieldError("request", "username", "must not be blank"));
    bindingResult.addError(new FieldError("request", "email", "must be a valid email"));
    MethodParameter methodParameter =
        new MethodParameter(
            GlobalExceptionHandlerTest.class.getDeclaredMethod("dummyTarget", String.class), 0);
    MethodArgumentNotValidException ex =
        new MethodArgumentNotValidException(methodParameter, bindingResult);

    // when
    ResponseEntity<ErrorResponse> response = handler.handleValidation(ex);

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(400);
    assertThat(response.getBody().error()).isEqualTo("Bad Request");
    assertThat(response.getBody().message()).isEqualTo("Validation failed");
    assertThat(response.getBody().timestamp()).isNotNull();
    assertThat(response.getBody().validationErrors())
        .containsExactlyInAnyOrderEntriesOf(
            Map.of("username", "must not be blank", "email", "must be a valid email"));
  }

  @Test
  @DisplayName(
      "Should return 400 with empty map when MethodArgumentNotValidException has no errors")
  void handleValidation_noFieldErrors_returns400WithEmptyMap() throws Exception {
    // given
    BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
    MethodParameter methodParameter =
        new MethodParameter(
            GlobalExceptionHandlerTest.class.getDeclaredMethod("dummyTarget", String.class), 0);
    MethodArgumentNotValidException ex =
        new MethodArgumentNotValidException(methodParameter, bindingResult);

    // when
    ResponseEntity<ErrorResponse> response = handler.handleValidation(ex);

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Validation failed");
    assertThat(response.getBody().validationErrors()).isEmpty();
  }

  @Test
  @DisplayName("Should return 500 with generic message for unexpected RuntimeException")
  void handleUnexpected_runtimeException_hidesInternalDetails() {
    // when
    ResponseEntity<ErrorResponse> response =
        handler.handleUnexpected(new RuntimeException("DB password leak"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().status()).isEqualTo(500);
    assertThat(response.getBody().error()).isEqualTo("Internal Server Error");
    assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
    assertThat(response.getBody().validationErrors()).isNull();
  }

  @Test
  @DisplayName("Should return 500 with generic message for unexpected checked Exception")
  void handleUnexpected_checkedException_returns500() {
    // when
    ResponseEntity<ErrorResponse> response = handler.handleUnexpected(new Exception("boom"));

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
  }

  @Test
  @DisplayName("Should serialize ErrorResponse JSON properly through MockMvc")
  void mockMvc_mapsAllExceptionsToExpectedHttpResponses() throws Exception {
    mockMvc
        .perform(get("/test/not-found"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.error").value("Not Found"))
        .andExpect(jsonPath("$.message").value("Missing resource"));

    mockMvc
        .perform(get("/test/conflict"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.message").value("Duplicate resource"));

    mockMvc
        .perform(get("/test/bad-request"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").value("Bad request"));

    mockMvc
        .perform(get("/test/forbidden"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403))
        .andExpect(jsonPath("$.message").value("Forbidden action"));

    mockMvc
        .perform(get("/test/access-denied"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403))
        .andExpect(jsonPath("$.message").value("Access denied"));

    mockMvc
        .perform(get("/test/unauthorized"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.message").value("Bad credentials"));

    mockMvc
        .perform(get("/test/error"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.message").value("An unexpected error occurred"));
  }

  @SuppressWarnings("unused")
  private void dummyTarget(String value) {}

  @RestController
  private static class FailingController {
    @GetMapping("/test/not-found")
    void notFound() {
      throw new ResourceNotFoundException("Missing resource");
    }

    @GetMapping("/test/conflict")
    void conflict() {
      throw new ConflictException("Duplicate resource");
    }

    @GetMapping("/test/bad-request")
    void badRequest() {
      throw new BadRequestException("Bad request");
    }

    @GetMapping("/test/forbidden")
    void forbidden() {
      throw new ForbiddenException("Forbidden action");
    }

    @GetMapping("/test/access-denied")
    void accessDenied() {
      throw new AccessDeniedException("Access denied");
    }

    @GetMapping("/test/unauthorized")
    void unauthorized() {
      throw new BadCredentialsException("Bad credentials");
    }

    @GetMapping("/test/error")
    void error() {
      throw new IllegalStateException("Sensitive internal message");
    }
  }
}
