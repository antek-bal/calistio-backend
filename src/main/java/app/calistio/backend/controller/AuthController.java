package app.calistio.backend.controller;

import app.calistio.backend.dto.user.LoginRequestDto;
import app.calistio.backend.dto.user.LoginResponseDto;
import app.calistio.backend.dto.user.RegistrationRequestDto;
import app.calistio.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<LoginResponseDto> register(
      @Valid @RequestBody RegistrationRequestDto request) {
    LoginResponseDto response = authService.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PostMapping("/login")
  public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
    LoginResponseDto response = authService.login(request);
    return ResponseEntity.ok(response);
  }
}
