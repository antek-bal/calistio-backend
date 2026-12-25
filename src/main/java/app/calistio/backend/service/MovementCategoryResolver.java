package app.calistio.backend.service;

import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MovementCategoryResolver {
  public static PushPull resolve(Collection<ExerciseMuscle> exerciseMuscles) {
    if (exerciseMuscles == null || exerciseMuscles.isEmpty()) { // avoiding NullPointerException
      return null;
    }

    EnumSet<PushPull> primaryCategories = EnumSet.noneOf(PushPull.class);
    exerciseMuscles.stream()
        .filter(Objects::nonNull)
        .filter(em -> em.getMuscleRole() == MuscleRole.PRIMARY) // only primary muscles
        .map(ExerciseMuscle::getMuscle)
        .filter(Objects::nonNull)
        .map(Muscle::getPushPull)
        .filter(Objects::nonNull)
        .forEach(primaryCategories::add);

    if (primaryCategories.size() == 1) {
      return primaryCategories.iterator().next(); // first element
    } else {
      return null;
    }
  }
}
