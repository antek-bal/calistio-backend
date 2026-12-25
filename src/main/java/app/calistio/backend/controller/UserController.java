package app.calistio.backend.controller;

import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.entity.AppUser;
import app.calistio.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
  private final UserService userService;

  @GetMapping("/me")
  public ResponseEntity<UserProfileDto> getUser(@AuthenticationPrincipal AppUser user) {
    UserProfileDto response = userService.profile(user);
    return ResponseEntity.ok(response);
  }
}
