package app.calistio.backend.repository;

import app.calistio.backend.entity.ExerciseMuscle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExerciseMuscleRepository extends JpaRepository<ExerciseMuscle, Long> {
  @Query(
      """
      SELECT em FROM ExerciseMuscle em
      JOIN FETCH em.muscle
      WHERE em.exercise.id = :exerciseId
      """)
  List<ExerciseMuscle> findAllByExerciseIdWithMuscle(@Param("exerciseId") Long exerciseId);

  @Query(
      """
      SELECT em FROM ExerciseMuscle em
      JOIN FETCH em.muscle
      JOIN FETCH em.exercise
      """)
  List<ExerciseMuscle> findAllWithMuscleAndExercise();

  boolean existsByExerciseIdAndMuscleId(Long exerciseId, Long muscleId);
}
