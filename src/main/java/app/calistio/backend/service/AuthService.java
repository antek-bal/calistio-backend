package app.calistio.backend.service;

import app.calistio.backend.dto.user.LoginRequestDto;
import app.calistio.backend.dto.user.LoginResponseDto;
import app.calistio.backend.dto.user.RegistrationRequestDto;
import app.calistio.backend.entity.AppUser;
import app.calistio.backend.exception.BadRequestException;
import app.calistio.backend.exception.ConflictException;
import app.calistio.backend.mapper.UserMapper;
import app.calistio.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public LoginResponseDto register(RegistrationRequestDto request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new ConflictException("Email is already registered");
    }
    if (userRepository.existsByUsername(request.username())) {
      throw new ConflictException("Username is already taken");
    }

    AppUser user = UserMapper.toEntity(request);
    user.setPassword(passwordEncoder.encode(request.password()));

    AppUser saved = userRepository.save(user);
    String token = jwtService.generateToken(saved);
    return new LoginResponseDto(token, "Bearer", UserMapper.toProfileDto(saved));
  }

  public LoginResponseDto login(LoginRequestDto request) {
    AppUser user =
        userRepository
            .findByUsername(request.username())
            .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new BadRequestException("Invalid username or password");
    }

    String token = jwtService.generateToken(user);
    return new LoginResponseDto(token, "Bearer", UserMapper.toProfileDto(user));
  }
}
