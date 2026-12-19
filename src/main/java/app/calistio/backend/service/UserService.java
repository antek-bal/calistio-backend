package app.calistio.backend.service;

import app.calistio.backend.dto.user.LoginRequestDto;
import app.calistio.backend.dto.user.LoginResponseDto;
import app.calistio.backend.dto.user.RegistrationRequestDto;
import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.entity.AppUser;
import app.calistio.backend.mapper.UserMapper;
import app.calistio.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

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

  public LoginResponseDto login(LoginRequestDto request) {
    AppUser user =
        userRepository
            .findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new BadCredentialsException("Invalid username or password");
    }

    String token = jwtService.generateToken(user);
    return new LoginResponseDto(token, "Bearer", UserMapper.toProfileDto(user));
  }

  public UserProfileDto profile(AppUser user) {
    return new UserProfileDto(user.getId(), user.getUsername(), user.getEmail());
  }
}
