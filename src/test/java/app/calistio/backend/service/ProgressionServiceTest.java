package app.calistio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import app.calistio.backend.dto.progression.ProgressionEdgeDto;
import app.calistio.backend.dto.progression.ProgressionGraphDto;
import app.calistio.backend.dto.progression.ProgressionNodeDto;
import app.calistio.backend.entity.Difficulty;
import app.calistio.backend.entity.EngagementType;
import app.calistio.backend.entity.Exercise;
import app.calistio.backend.entity.ExerciseMuscle;
import app.calistio.backend.entity.ExerciseProgression;
import app.calistio.backend.entity.Muscle;
import app.calistio.backend.entity.MuscleRole;
import app.calistio.backend.entity.PushPull;
import app.calistio.backend.entity.UpperLower;
import app.calistio.backend.exception.ResourceNotFoundException;
import app.calistio.backend.repository.ExerciseMuscleRepository;
import app.calistio.backend.repository.ExerciseProgressionRepository;
import app.calistio.backend.repository.ExerciseRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProgressionServiceTest {

  @Mock private ExerciseRepository exerciseRepository;
  @Mock private ExerciseMuscleRepository exerciseMuscleRepository;
  @Mock private ExerciseProgressionRepository exerciseProgressionRepository;

  @InjectMocks private ProgressionService progressionService;

  private static Exercise exercise(Long id, String name) {
    return exercise(id, name, null);
  }

  private static Exercise exercise(Long id, String name, Difficulty difficulty) {
    return Exercise.builder().id(id).name(name).difficulty(difficulty).build();
  }

  private static Muscle muscle(Long id, String name, PushPull pushPull) {
    return Muscle.builder()
        .id(id)
        .name(name)
        .pushPull(pushPull)
        .upperLower(UpperLower.UPPER)
        .build();
  }

  private static ExerciseMuscle em(Exercise exercise, Muscle muscle) {
    return new ExerciseMuscle(null, EngagementType.DYNAMIC, MuscleRole.PRIMARY, exercise, muscle);
  }

  private static ExerciseProgression edge(Exercise parent, Exercise child) {
    return new ExerciseProgression(null, child, parent);
  }

  @Test
  @DisplayName("Should return full graph with all nodes and edges")
  void getFullGraph_withExercisesMusclesAndEdges_returnsFullGraph() {
    // given
    Exercise e1 = exercise(1L, "Incline Push-up", Difficulty.FOUNDATION);
    Exercise e2 = exercise(2L, "Push-up", Difficulty.BEGINNER);
    Exercise e3 = exercise(3L, "Isolated Exercise", null);
    Muscle chest = muscle(10L, "Chest", PushPull.PUSH);

    when(exerciseRepository.findAll()).thenReturn(List.of(e1, e2, e3));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(List.of(em(e1, chest), em(e2, chest)));
    when(exerciseProgressionRepository.findAll()).thenReturn(List.of(edge(e1, e2)));

    // when
    ProgressionGraphDto graph = progressionService.getFullGraph();

    // then
    assertThat(graph.nodes())
        .containsExactly(
            new ProgressionNodeDto(1L, "Incline Push-up", Difficulty.FOUNDATION, PushPull.PUSH),
            new ProgressionNodeDto(2L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH),
            new ProgressionNodeDto(3L, "Isolated Exercise", null, null));
    assertThat(graph.edges()).containsExactly(new ProgressionEdgeDto(1L, 2L));
  }

  @Test
  @DisplayName("Should return empty nodes and edges when repositories are empty")
  void getFullGraph_emptyRepositories_returnsEmptyGraph() {
    // given
    when(exerciseRepository.findAll()).thenReturn(List.of());
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());
    when(exerciseProgressionRepository.findAll()).thenReturn(List.of());

    // when
    ProgressionGraphDto graph = progressionService.getFullGraph();

    // then
    assertThat(graph.nodes()).isEmpty();
    assertThat(graph.edges()).isEmpty();
  }

  @Test
  @DisplayName("Should return all nodes and empty edges when no progressions exist")
  void getFullGraph_noProgressions_returnsNodesAndEmptyEdges() {
    // given
    Exercise e1 = exercise(1L, "Plank");
    when(exerciseRepository.findAll()).thenReturn(List.of(e1));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());
    when(exerciseProgressionRepository.findAll()).thenReturn(List.of());

    // when
    ProgressionGraphDto graph = progressionService.getFullGraph();

    // then
    assertThat(graph.nodes()).containsExactly(new ProgressionNodeDto(1L, "Plank", null, null));
    assertThat(graph.edges()).isEmpty();
  }

  @Test
  @DisplayName("Should throw ResourceNotFoundException when requested exercise does not exist")
  void getProgressionForExercise_missingExercise_throwsResourceNotFoundException() {
    // given
    when(exerciseRepository.findById(404L)).thenReturn(Optional.empty());

    // when / then
    assertThatThrownBy(() -> progressionService.getProgressionForExercise(404L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Exercise not found with id: 404");

    verify(exerciseRepository).findById(404L);
    verifyNoMoreInteractions(exerciseRepository);
    verifyNoInteractions(exerciseProgressionRepository, exerciseMuscleRepository);
  }

  @Test
  @DisplayName("Should return single node and empty edges for isolated exercise")
  void getProgressionForExercise_isolatedExercise_returnsOnlyThatNode() {
    // given
    Exercise isolated = exercise(5L, "Plank", Difficulty.BEGINNER);
    Exercise e10 = exercise(10L, "Row");
    Exercise e11 = exercise(11L, "Pull-up");
    Muscle core = muscle(1L, "Abs", PushPull.CORE);

    when(exerciseRepository.findById(5L)).thenReturn(Optional.of(isolated));
    when(exerciseRepository.findAll()).thenReturn(List.of(isolated, e10, e11));
    when(exerciseProgressionRepository.findAll()).thenReturn(List.of(edge(e10, e11)));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(List.of(em(isolated, core)));

    // when
    ProgressionGraphDto graph = progressionService.getProgressionForExercise(5L);

    // then
    assertThat(graph.nodes())
        .containsExactly(new ProgressionNodeDto(5L, "Plank", Difficulty.BEGINNER, PushPull.CORE));
    assertThat(graph.edges()).isEmpty();
  }

  @Test
  @DisplayName(
      "Should collect ancestors and descendants for linear chain while excluding unrelated")
  void getProgressionForExercise_linearChain_returnsConnectedComponent() {
    // given
    Exercise e1 = exercise(1L, "Wall Push-up", Difficulty.FOUNDATION);
    Exercise e2 = exercise(2L, "Incline Push-up", Difficulty.FOUNDATION);
    Exercise e3 = exercise(3L, "Push-up", Difficulty.BEGINNER);
    Exercise e4 = exercise(4L, "Diamond Push-up", Difficulty.INTERMEDIATE);
    Exercise e10 = exercise(10L, "Tuck FL");
    Exercise e11 = exercise(11L, "Full FL");
    Muscle chest = muscle(100L, "Chest", PushPull.PUSH);

    List<Exercise> allExercises = List.of(e1, e2, e3, e4, e10, e11);
    List<ExerciseProgression> allEdges =
        List.of(edge(e1, e2), edge(e2, e3), edge(e3, e4), edge(e10, e11));

    when(exerciseRepository.findAll()).thenReturn(allExercises);
    when(exerciseProgressionRepository.findAll()).thenReturn(allEdges);
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise())
        .thenReturn(List.of(em(e1, chest), em(e3, chest)));

    // middle node
    when(exerciseRepository.findById(2L)).thenReturn(Optional.of(e2));
    ProgressionGraphDto middleGraph = progressionService.getProgressionForExercise(2L);
    assertThat(middleGraph.nodes())
        .containsExactly(
            new ProgressionNodeDto(1L, "Wall Push-up", Difficulty.FOUNDATION, PushPull.PUSH),
            new ProgressionNodeDto(2L, "Incline Push-up", Difficulty.FOUNDATION, null),
            new ProgressionNodeDto(3L, "Push-up", Difficulty.BEGINNER, PushPull.PUSH),
            new ProgressionNodeDto(4L, "Diamond Push-up", Difficulty.INTERMEDIATE, null));
    assertThat(middleGraph.edges())
        .containsExactly(
            new ProgressionEdgeDto(1L, 2L),
            new ProgressionEdgeDto(2L, 3L),
            new ProgressionEdgeDto(3L, 4L));

    // root node
    when(exerciseRepository.findById(1L)).thenReturn(Optional.of(e1));
    ProgressionGraphDto rootGraph = progressionService.getProgressionForExercise(1L);
    assertThat(rootGraph.nodes())
        .extracting(ProgressionNodeDto::exerciseId)
        .containsExactly(1L, 2L, 3L, 4L);
    assertThat(rootGraph.edges()).hasSize(3);

    // leaf node
    when(exerciseRepository.findById(4L)).thenReturn(Optional.of(e4));
    ProgressionGraphDto leafGraph = progressionService.getProgressionForExercise(4L);
    assertThat(leafGraph.nodes())
        .extracting(ProgressionNodeDto::exerciseId)
        .containsExactly(1L, 2L, 3L, 4L);
    assertThat(leafGraph.edges()).hasSize(3);
  }

  @Test
  @DisplayName("Should deduplicate visited nodes in diamond DAG traversal")
  void getProgressionForExercise_diamondDag_returnsUniqueNodesAndAllEdges() {
    // given
    Exercise e1 = exercise(1L, "Base");
    Exercise e2 = exercise(2L, "Left");
    Exercise e3 = exercise(3L, "Right");
    Exercise e4 = exercise(4L, "Peak");

    List<Exercise> allExercises = List.of(e1, e2, e3, e4);
    List<ExerciseProgression> allEdges =
        List.of(edge(e1, e2), edge(e1, e3), edge(e2, e4), edge(e3, e4));

    when(exerciseRepository.findAll()).thenReturn(allExercises);
    when(exerciseProgressionRepository.findAll()).thenReturn(allEdges);
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());

    // from top
    when(exerciseRepository.findById(1L)).thenReturn(Optional.of(e1));
    ProgressionGraphDto fromTop = progressionService.getProgressionForExercise(1L);
    assertThat(fromTop.nodes())
        .extracting(ProgressionNodeDto::exerciseId)
        .containsExactly(1L, 2L, 3L, 4L);
    assertThat(fromTop.edges())
        .containsExactly(
            new ProgressionEdgeDto(1L, 2L),
            new ProgressionEdgeDto(1L, 3L),
            new ProgressionEdgeDto(2L, 4L),
            new ProgressionEdgeDto(3L, 4L));

    // from bottom
    when(exerciseRepository.findById(4L)).thenReturn(Optional.of(e4));
    ProgressionGraphDto fromBottom = progressionService.getProgressionForExercise(4L);
    assertThat(fromBottom.nodes())
        .extracting(ProgressionNodeDto::exerciseId)
        .containsExactly(1L, 2L, 3L, 4L);
    assertThat(fromBottom.edges()).hasSize(4);
  }

  @Test
  @DisplayName("Should exclude sibling branch edges where only parent is in relevantIds")
  void getProgressionForExercise_siblingBranch_excludesSiblingNodeAndEdge() {
    // given
    Exercise root = exercise(1L, "Push-up");
    Exercise target = exercise(2L, "Archer Push-up");
    Exercise sibling = exercise(3L, "Diamond Push-up");
    Exercise unrelatedParent = exercise(10L, "Row");
    Exercise unrelatedChild = exercise(11L, "Pull-up");

    when(exerciseRepository.findById(2L)).thenReturn(Optional.of(target));
    when(exerciseRepository.findAll())
        .thenReturn(List.of(root, target, sibling, unrelatedParent, unrelatedChild));
    when(exerciseProgressionRepository.findAll())
        .thenReturn(
            List.of(
                edge(root, target), edge(root, sibling), edge(unrelatedParent, unrelatedChild)));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());

    // when
    ProgressionGraphDto graph = progressionService.getProgressionForExercise(2L);

    // then
    assertThat(graph.nodes()).extracting(ProgressionNodeDto::exerciseId).containsExactly(1L, 2L);
    assertThat(graph.edges()).containsExactly(new ProgressionEdgeDto(1L, 2L));
  }

  @Test
  @DisplayName("Should terminate cleanly when progressions contain a cycle")
  void getProgressionForExercise_cycleInGraph_terminatesWithoutInfiniteLoop() {
    // given
    Exercise e1 = exercise(1L, "A");
    Exercise e2 = exercise(2L, "B");

    when(exerciseRepository.findById(1L)).thenReturn(Optional.of(e1));
    when(exerciseRepository.findAll()).thenReturn(List.of(e1, e2));
    when(exerciseProgressionRepository.findAll()).thenReturn(List.of(edge(e1, e2), edge(e2, e1)));
    when(exerciseMuscleRepository.findAllWithMuscleAndExercise()).thenReturn(List.of());

    // when
    ProgressionGraphDto graph = progressionService.getProgressionForExercise(1L);

    // then
    assertThat(graph.nodes()).extracting(ProgressionNodeDto::exerciseId).containsExactly(1L, 2L);
    assertThat(graph.edges())
        .containsExactly(new ProgressionEdgeDto(1L, 2L), new ProgressionEdgeDto(2L, 1L));
  }
}
