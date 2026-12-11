package app.calistio.backend.service;

import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Collection;
import java.util.EnumSet;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MovementCategoryResolver {
    public static PushPull resolve(Collection<ExerciseMuscle> exerciseMuscles) {
        if (exerciseMuscles == null || exerciseMuscles.isEmpty()) { // avoiding NullPointerException
            return null;
        }

        EnumSet<PushPull> primaryCategories = EnumSet.noneOf(PushPull.class);
        exerciseMuscles.stream()
                .filter(em -> em.getMuscleRole() == MuscleRole.PRIMARY) // only primary muscles
                .forEach(pm -> primaryCategories.add(pm.getMuscle().getPushPull())); // only unique categories

        if (primaryCategories.size() == 1) {
            return primaryCategories.iterator().next(); // first element
        } else {
            return null;
        }
    }
}
