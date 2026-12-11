package app.calistio.backend.mapper;

import app.calistio.backend.dto.user.UserProfileDto;
import app.calistio.backend.dto.user.UserPublicDto;
import app.calistio.backend.dto.user.UserRegistrationRequestDto;
import app.calistio.backend.entity.AppUser;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserMapper {
  public static UserProfileDto toProfileDto(AppUser entity) {
    if (entity == null) {
      return null;
    }
    return new UserProfileDto(entity.getId(), entity.getUsername(), entity.getEmail());
  }

  public static UserPublicDto toPublicDto(AppUser entity) {
    if (entity == null) {
      return null;
    }
    return new UserPublicDto(entity.getId(), entity.getUsername());
  }

  public static AppUser toEntity(UserRegistrationRequestDto dto) {
    if (dto == null) {
      return null;
    }
    AppUser user = new AppUser();
    user.setUsername(dto.username());
    user.setEmail(dto.email());
    return user;
  }
}
