package app.calistio.backend.service;

import app.calistio.backend.dto.muscle.MuscleDto;
import app.calistio.backend.mapper.MuscleMapper;
import app.calistio.backend.repository.MuscleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MuscleService {
  private final MuscleRepository muscleRepository;

  @Transactional(readOnly = true)
  public List<MuscleDto> findAll() {
    return muscleRepository.findAll().stream().map(MuscleMapper::toMuscleDto).toList();
  }
}
