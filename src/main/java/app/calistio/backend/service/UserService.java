package app.calistio.backend.service;

import app.calistio.backend.dto.user.LoginRequestDto;
import app.calistio.backend.dto.user.RegistrationRequestDto;
import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.entity.AppUser;
import app.calistio.backend.mapper.UserMapper;
import app.calistio.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserProfileDto register(RegistrationRequestDto request) {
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

  public void login(LoginRequestDto request) {
    Optional<AppUser> user = userRepository.findByUsername(request.username());
    if (user.isEmpty()
        || !user.get().getPassword().equals(passwordEncoder.encode(request.password()))) {
      throw new BadCredentialsException("Invalid username or password");
    }
  }
}
