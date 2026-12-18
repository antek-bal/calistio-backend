package app.calistio.backend.mapper;

import app.calistio.backend.dto.muscle.MuscleDto;
import app.calistio.backend.entity.Muscle;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MuscleMapper {
  public static MuscleDto toMuscleDto(Muscle entity) {
    if (entity == null) {
      return null;
    }

    return new MuscleDto(
        entity.getId(), entity.getName(), entity.getPushPull(), entity.getUpperLower());
  }
}
