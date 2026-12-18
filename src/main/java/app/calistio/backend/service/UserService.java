package app.calistio.backend.service;

import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.dto.user.UserRegistrationRequestDto;
import app.calistio.backend.entity.AppUser;
import app.calistio.backend.mapper.UserMapper;
import app.calistio.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserProfileDto register(UserRegistrationRequestDto request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new IllegalArgumentException("Email is already registered");
    }
    if (userRepository.existsByUsername(request.username())) {
      throw new IllegalArgumentException("Username is already taken");
    }

    AppUser user = UserMapper.toEntity(request);
    user.setPassword(passwordEncoder.encode(request.password()));

    AppUser saved = userRepository.save(user);
    return UserMapper.toProfileDto(saved);
  }
}
