package app.calistio.backend.repository;

import app.calistio.backend.entity.ExerciseProgression;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseProgressionRepository extends JpaRepository<ExerciseProgression, Long> {

  List<ExerciseProgression> findAllByParentExerciseId(Long parentExerciseId);

  List<ExerciseProgression> findAllByExerciseId(Long exerciseId);

  boolean existsByParentExerciseIdAndExerciseId(Long parentExerciseId, Long exerciseId);
}
