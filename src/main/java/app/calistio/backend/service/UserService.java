package app.calistio.backend.service;

import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.entity.AppUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
  public UserProfileDto profile(AppUser user) {
    return new UserProfileDto(user.getId(), user.getUsername(), user.getEmail());
  }
}
