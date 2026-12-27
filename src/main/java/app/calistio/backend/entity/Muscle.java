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
public class Muscle {
  @Id @GeneratedValue private Long id;
  private String name;

  @Enumerated(EnumType.STRING)
  private PushPull pushPull;

  @Enumerated(EnumType.STRING)
  private UpperLower upperLower;
}
