package app.calistio.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exercise {
  @Id @GeneratedValue private Long id;
  private String name;
  private String description;

  @Enumerated(EnumType.STRING)
  private Difficulty difficulty;
}
