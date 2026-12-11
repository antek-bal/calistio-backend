package app.calistio.backend.dto.progression;

import java.util.List;

public record ProgressionGraphDto(
        List<ProgressionNodeDto> nodes,
        List<ProgressionEdgeDto> edges
) {
}
