package app.calistio.backend;

import app.calistio.backend.entity.*;
import app.calistio.backend.repository.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
class LoadDatabase {
  private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

  @Bean
  @Order(0)
  CommandLineRunner initUsers(UserRepository repository, PasswordEncoder passwordEncoder) {
    return args -> {
      if (repository.count() > 0) {
        return;
      }
      AppUser saved =
          repository.save(
              AppUser.builder()
                  .username("jdoe1")
                  .email("johndoe@example.com")
                  .password(passwordEncoder.encode("password123"))
                  .build());
      log.info("Preloaded default user: {}", saved.getUsername());
    };
  }

  @Bean
  @Order(1)
  CommandLineRunner initMuscles(MuscleRepository repository) {
    return args -> {
      if (repository.count() > 0) {
        return;
      }
      List<Muscle> muscles =
          List.of(
              // UPPER - PUSH
              Muscle.builder()
                  .name("Upper Chest")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Lower Chest")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Front Delts")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Side Delts")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Triceps")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Serratus Anterior")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.UPPER)
                  .build(),

              // UPPER - PULL
              Muscle.builder()
                  .name("Rear Delts")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Traps")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Upper Back")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Lats")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Lower Back")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Biceps")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),
              Muscle.builder()
                  .name("Forearms")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.UPPER)
                  .build(),

              // CORE
              Muscle.builder()
                  .name("Upper Abs")
                  .pushPull(PushPull.CORE)
                  .upperLower(UpperLower.CORE)
                  .build(),
              Muscle.builder()
                  .name("Lower Abs")
                  .pushPull(PushPull.CORE)
                  .upperLower(UpperLower.CORE)
                  .build(),
              Muscle.builder()
                  .name("Obliques")
                  .pushPull(PushPull.CORE)
                  .upperLower(UpperLower.CORE)
                  .build(),
              Muscle.builder()
                  .name("Hip Flexors")
                  .pushPull(PushPull.CORE)
                  .upperLower(UpperLower.CORE)
                  .build(),

              // LOWER
              Muscle.builder()
                  .name("Quads")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.LOWER)
                  .build(),
              Muscle.builder()
                  .name("Glutes")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.LOWER)
                  .build(),
              Muscle.builder()
                  .name("Calves")
                  .pushPull(PushPull.PUSH)
                  .upperLower(UpperLower.LOWER)
                  .build(),
              Muscle.builder()
                  .name("Adductors")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.LOWER)
                  .build(),
              Muscle.builder()
                  .name("Hamstrings")
                  .pushPull(PushPull.PULL)
                  .upperLower(UpperLower.LOWER)
                  .build());

      muscles.forEach(muscle -> log.info("Preloading " + repository.save(muscle)));
    };
  }

  @Bean
  @Order(2)
  CommandLineRunner initExercises(ExerciseRepository repository) {
    return args -> {
      if (repository.count() > 0) {
        return;
      }
      List<Exercise> exercises =
          List.of(
              // STATIC: CORE BASE
              buildExercise(
                  "Knee Plank",
                  "Beginner forearm plank variation performed with knees resting on the ground.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Plank",
                  "Isometric forearm hold maintaining a straight, braced line from head to heels.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "High Plank",
                  "Straight-arm plank position with hands under shoulders and active scapular protraction.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Side Plank",
                  "Lateral isometric hold supported on one forearm to target the obliques and core.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Tuck Hollow Body Hold",
                  "Supine core brace with lower back pressed flat to the floor and knees tucked.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Hollow Body Hold",
                  "Fundamental gymnastic core shape with arms and legs extended while keeping lower back flat.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Superman Hold",
                  "Prone isometric arch hold engaging the lower back, glutes, and upper back.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Reverse Plank",
                  "Supine straight-arm bridge hold strengthening the posterior chain and shoulder extension.",
                  Difficulty.BEGINNER),

              // STATIC: PUSH, SUPPORT & PLANCHE
              buildExercise(
                  "Bottom of Push-up Hold",
                  "Isometric hold at the lowest position of a push-up with elbows tucked and chest hovering.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Elbow Lever",
                  "Horizontal balance holding the body straight with elbows braced into the abdomen.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "One-Arm Elbow Lever",
                  "Unilateral horizontal balance supported on a single elbow tucked into the core.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Planche Lean",
                  "High plank with shoulders shifted forward past the wrists and protracted scapulae.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Pseudo Planche Hold",
                  "Deep forward-leaning straight-arm hold mimicking planche shoulder torque.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tuck Planche",
                  "Straight-arm balance with knees tucked tightly to the chest and hips at shoulder level.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Super Tuck Planche",
                  "Tuck planche variation with knees tucked slightly open and hips elevated higher.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Advanced Tuck Planche",
                  "Planche hold with a flat back, hips pushed back, and knees aligned under hips.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "One-Leg Planche",
                  "Planche hold with one leg fully extended and the other tucked toward the chest.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straddle Planche",
                  "Horizontal straight-arm balance with legs spread wide to reduce lever length.",
                  Difficulty.ELITE),
              buildExercise(
                  "Half-Lay Planche",
                  "Planche hold with hips fully extended and knees bent at 90 degrees.",
                  Difficulty.ELITE),
              buildExercise(
                  "Full Planche",
                  "Full horizontal straight-arm hold with legs together and body parallel to the ground.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Maltese",
                  "Extreme horizontal straight-arm hold on rings or floor with arms spread wide beside the body.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Zanetti",
                  "Ultra-elite ring maltese variation performed with a wider, slightly elevated arm angle.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Straddle One-Arm Planche",
                  "Unilateral straddle planche balance requiring extreme shoulder and core strength.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "One-Arm Planche",
                  "Full horizontal planche balance supported on a single straight arm.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Support Hold",
                  "Top dip position on parallel bars with locked elbows and depressed shoulders.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Bottom of Dip Hold",
                  "Isometric hold at the bottom of a dip with controlled shoulder extension.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "RTO Support Hold",
                  "Rings-turned-out support hold with locked elbows, external shoulder rotation, and depressed scapulae.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Iron Cross",
                  "Iconic ring hold with body vertical and straight arms extended horizontally to the sides.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Inverted Cross",
                  "Upside-down ring cross performed in a handstand line with straight arms out to the sides.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Victorian Cross",
                  "Supine horizontal ring hold (reverse maltese) with arms extended wide beside the torso.",
                  Difficulty.WORLD_CLASS),

              // STATIC: HANDSTAND & BALANCE
              buildExercise(
                  "Frog Stand",
                  "Entry-level balance with knees resting on the outside of bent elbows.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Crow Pose",
                  "Arm balance with knees placed high on the triceps and arms slightly bent.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Crane Pose",
                  "Straight-arm crow variation with knees resting on the upper triceps.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tuck Headstand",
                  "Tripod or forearm headstand with knees tucked closely toward the chest.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Headstand",
                  "Inverted vertical hold balancing on the crown of the head and hands.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Pike Hold",
                  "Inverted V-shape hold on the floor loading the shoulders before vertical inversions.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Elevated Pike Hold",
                  "Pike hold with feet elevated on a box or bench to stack hips over shoulders.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Handstand (Back to Wall)",
                  "Wall-assisted handstand kicked up with back facing the wall to build overhead strength.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Handstand (Chest to Wall)",
                  "Wall-assisted handstand facing the wall to develop proper hollow alignment and balance.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tuck Handstand",
                  "Handstand variation held with knees tucked to the chest and a tight core.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Stag Handstand",
                  "Handstand with legs split in a controlled bent-knee stag position for balance drills.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Straddle Handstand",
                  "Handstand performed with straight legs opened into a wide straddle.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Free Handstand",
                  "Freestanding vertical inversion balanced solely on both hands.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Finger-Assisted One-Arm Handstand",
                  "One-arm handstand progression with fingertips of the off-hand lightly stabilizing on the floor.",
                  Difficulty.ELITE),
              buildExercise(
                  "Tuck One-Arm Handstand",
                  "Freestanding one-arm handstand with legs tucked to lower the center of mass.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Stag One-Arm Handstand",
                  "Freestanding one-arm handstand held in a stag leg split.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Straddle One-Arm Handstand",
                  "Freestanding one-arm handstand with legs extended wide in a straddle.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "One-Arm Handstand",
                  "Full straight-body vertical balance performed on a single arm.",
                  Difficulty.WORLD_CLASS),

              // STATIC: PULL, FRONT LEVER & BACK LEVER
              buildExercise(
                  "Dead Hang",
                  "Passive two-arm bar hang building grip strength and shoulder decompression.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Active Hang",
                  "Bar hang with depressed and slightly retracted scapulae.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "One-Arm Dead Hang",
                  "Single-arm passive hang developing unilateral grip and shoulder durability.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "One-Arm Active Hang",
                  "Single-arm hang with active scapular depression and anti-rotation control.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "90-Degree Bent-Arm Hang",
                  "Isometric pull-up hold with elbows bent at 90 degrees.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Top of Pull-up Hold",
                  "Isometric hold at the top of a pull-up with chin over the bar.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Hanging Tuck Hold",
                  "Bar hang with knees tucked tightly to the chest.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Hanging Leg Hold",
                  "Bar hang holding straight legs horizontally at 90 degrees (hanging L-sit).",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Inverted Hang",
                  "Upside-down vertical hang on bar or rings with hips extended.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "German Hang",
                  "Deep shoulder extension stretch held behind the body on rings or bar.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tuck Back Lever",
                  "Horizontal prone lever behind the arms with knees tucked.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Advanced Tuck Back Lever",
                  "Back lever with a flat back and knees extended away from the chest.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "One-Leg Back Lever",
                  "Back lever with one leg fully extended and the other tucked.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straddle Back Lever",
                  "Back lever held horizontally with legs extended in a wide straddle.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Half-Lay Back Lever",
                  "Back lever with hips fully open and knees bent at 90 degrees.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Full Back Lever",
                  "Full horizontal prone hold facing downward with straight body behind the arms.",
                  Difficulty.ELITE),
              buildExercise(
                  "Tuck Front Lever",
                  "Horizontal supine hold under the bar with straight arms and knees tucked.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Advanced Tuck Front Lever",
                  "Front lever with a flat back and knees pushed back to open the hip angle.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "One-Leg Front Lever",
                  "Front lever with one leg fully extended and the other tucked.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straddle Front Lever",
                  "Horizontal front lever with straight legs spread wide.",
                  Difficulty.ELITE),
              buildExercise(
                  "Half-Lay Front Lever",
                  "Front lever with straight torso and thighs, knees bent at 90 degrees.",
                  Difficulty.ELITE),
              buildExercise(
                  "Full Front Lever",
                  "Full horizontal straight-body hold facing upward beneath the bar or rings.",
                  Difficulty.ELITE),
              buildExercise(
                  "Touch Front Lever",
                  "Front lever variation held with hips or torso actively pulled up to touch the bar.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "One-Arm Front Lever",
                  "Full horizontal front lever performed while hanging from a single arm.",
                  Difficulty.WORLD_CLASS),

              // STATIC: L-SIT, V-SIT & MANNA
              buildExercise(
                  "Low L-Sit",
                  "Seated support hold with hips lifted and heels resting lightly on the floor.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Tuck L-Sit",
                  "Support hold with knees pulled up to the chest and hips depressed.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "One-Leg L-Sit",
                  "L-sit hold with one leg fully extended horizontally and the other tucked.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "L-Sit",
                  "Classic straight-arm support hold with both legs locked out horizontally at 90 degrees.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Straddle L-Sit",
                  "Straight-arm hold with legs lifted horizontally in a wide straddle.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "V-Sit",
                  "Elevated compression hold with straight legs lifted well above parallel.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "High V-Sit",
                  "Advanced V-sit with legs pulled close to the chest past a 45-degree angle.",
                  Difficulty.ELITE),
              buildExercise(
                  "Manna",
                  "World-class compression hold with hips pushed forward past the hands and legs horizontal behind.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Seated Pike Compression Hold",
                  "Floor drill lifting straight legs off the ground in a seated pike position.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Seated Straddle Compression Hold",
                  "Floor drill lifting straight legs off the ground in a seated straddle position.",
                  Difficulty.BEGINNER),

              // STATIC: DRAGON FLAG & HUMAN FLAG
              buildExercise(
                  "Tuck Dragon Flag",
                  "Isometric dragon flag hold performed with knees tucked to shorten the lever.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "One-Leg Dragon Flag",
                  "Dragon flag hold with one leg straight and the other tucked.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Straddle Dragon Flag",
                  "Dragon flag hold with straight legs spread wide.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Full Dragon Flag",
                  "Full straight-body supine lever supported only on the upper back and shoulders.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Tuck Human Flag",
                  "Side-lever hold on a vertical pole with knees tucked to the chest.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "One-Leg Human Flag",
                  "Human flag hold with one leg extended and the other tucked.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straddle Human Flag",
                  "Horizontal side-lever hold on a vertical pole with legs spread wide.",
                  Difficulty.ELITE),
              buildExercise(
                  "Full Human Flag",
                  "Full horizontal body hold parallel to the ground gripping a vertical pole.",
                  Difficulty.ELITE),
              buildExercise(
                  "Vertical Flag",
                  "Vertical human flag variation gripping a pole close to the torso.",
                  Difficulty.WORLD_CLASS),

              // DYNAMIC: PUSH-UPS & PLANCHE PUSH-UPS
              buildExercise(
                  "Scapula Push-up",
                  "Straight-arm push-up focusing solely on scapular protraction and retraction.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Wall Push-up",
                  "Standing incline push-up performed against a wall.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Incline Push-up",
                  "Push-up with hands elevated on a bench or bar to reduce load.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Knee Push-up",
                  "Push-up regression performed with knees resting on the floor.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Negative Push-up",
                  "Slow, controlled eccentric lowering phase of a full push-up.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Push-up",
                  "Fundamental horizontal pressing exercise moving a braced body through full range.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Wide Push-up",
                  "Push-up variation with hands placed wider than shoulder width to emphasize the chest.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Diamond Push-up",
                  "Close-grip push-up with hands forming a diamond shape under the chest.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tricep Extension (Bodyweight)",
                  "Bodyweight skull-crusher performed by hinging at the elbows against a bar or floor.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tiger Bend Push-up",
                  "Pressing from a forearm plank position up onto the hands using heavy tricep drive.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Decline Push-up",
                  "Push-up with feet elevated to shift load toward the upper chest and shoulders.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Archer Push-up",
                  "Wide unilateral-biased push-up shifting weight onto one working arm while the other extends.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Typewriter Push-up",
                  "Horizontal side-to-side shift performed at the bottom of a wide push-up.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Assisted One-Arm Push-up",
                  "One-arm push-up using an elevated surface or assisting fingers on the off-hand.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "One-Arm Push-up",
                  "Full single-arm push-up controlling torso rotation and shoulder stability.",
                  Difficulty.ELITE),
              buildExercise(
                  "Clapping Push-up",
                  "Explosive plyometric push-up driving high enough to clap hands in mid-air.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Ring Push-up",
                  "Push-up performed on gymnastic rings requiring heightened stabilizer activation.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Pseudo Planche Push-up",
                  "Forward-leaning push-up with hands near the waist and maximal shoulder protraction.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Tuck Planche Push-up",
                  "Dynamic pressing reps performed while maintaining a tuck planche balance.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straddle Planche Push-up",
                  "Dynamic pressing reps performed from a straddle planche position.",
                  Difficulty.ELITE),
              buildExercise(
                  "Full Planche Push-up",
                  "Full horizontal planche bent-arm pressing reps with legs together.",
                  Difficulty.WORLD_CLASS),

              // DYNAMIC: PIKE PUSH-UPS, HSPU & PRESS TO HANDSTAND
              buildExercise(
                  "Pike Push-up",
                  "Overhead pressing drill performed in an inverted V-shape on the floor.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Elevated Pike Push-up",
                  "Pike push-up with feet elevated to increase vertical pressing angle.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Deficit Pike Push-up",
                  "Elevated pike push-up with hands on parallettes or blocks for deeper range of motion.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Negative Wall HSPU",
                  "Controlled eccentric lowering phase of a wall-assisted handstand push-up.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Wall HSPU (Back to Wall)",
                  "Handstand push-up performed with back facing the wall for balance.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Wall HSPU (Chest to Wall)",
                  "Strict handstand push-up facing the wall maintaining hollow body alignment.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Deficit Wall HSPU",
                  "Deep-range wall handstand push-up performed on parallettes or blocks.",
                  Difficulty.ELITE),
              buildExercise(
                  "Free HSPU",
                  "Freestanding handstand push-up without wall support.",
                  Difficulty.ELITE),
              buildExercise(
                  "Deep Free HSPU",
                  "Freestanding handstand push-up performed through a full deficit range of motion.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "Bent-Arm Press to Handstand",
                  "Pressing into a handstand using bent elbows to assist the transition.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Tuck Press to Handstand",
                  "Straight-arm press from a tucked position up into a vertical handstand.",
                  Difficulty.ELITE),
              buildExercise(
                  "Straddle Press to Handstand",
                  "Straight-arm press lifting wide legs up into a handstand.",
                  Difficulty.ELITE),
              buildExercise(
                  "Pike Press to Handstand",
                  "Straight-arm press lifting locked legs together in a pike into a handstand.",
                  Difficulty.WORLD_CLASS),

              // DYNAMIC: DIPS
              buildExercise(
                  "Bench Dip",
                  "Regression dip performed with hands behind the back on a bench and feet on the floor.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Negative Dip",
                  "Slow, controlled eccentric lowering phase of a parallel bar dip.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Band-Assisted Dip",
                  "Parallel bar dip performed with a resistance band supporting part of the bodyweight.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Dip",
                  "Fundamental vertical pressing exercise on parallel bars.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Forward-Leaning Dip",
                  "Parallel bar dip with a pronounced torso lean to emphasize chest and front delts.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Weighted Dip",
                  "Parallel bar dip performed with additional external load.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Ring Dip",
                  "Dip performed on unstable gymnastic rings requiring shoulder control.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "RTO Dip",
                  "Ring dip finishing with rings turned outward at the top of every rep.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straight Bar Dip",
                  "Dip performed in front of a single straight bar, key for muscle-up strength.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Korean Dip",
                  "Straight-bar dip performed with the bar positioned behind the lower back.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Russian Dip",
                  "Dip transitioning from hands onto forearms along the parallel bars and back up.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Impossible Dip",
                  "Extreme elbow-extension dip pressing straight up from the elbows on parallel bars.",
                  Difficulty.WORLD_CLASS),

              // DYNAMIC: PULL-UPS & AUSTRALIAN PULL-UPS
              buildExercise(
                  "Scapula Pull-up",
                  "Straight-arm bar exercise isolating scapular depression and elevation.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Incline Australian Pull-up",
                  "High-angle inverted row reducing the percentage of bodyweight pulled.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Australian Pull-up (Overhand)",
                  "Horizontal inverted row with a pronated grip beneath a low bar.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Australian Pull-up (Underhand)",
                  "Horizontal inverted row with a supinated grip emphasizing the biceps.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Australian Pull-up (Wide)",
                  "Inverted row with a wide grip targeting the upper back and rear delts.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Ring Row",
                  "Inverted row performed on gymnastic rings allowing natural wrist rotation.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Elevated Australian Pull-up",
                  "Inverted row with feet elevated to increase horizontal pulling difficulty.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Archer Australian Pull-up",
                  "Wide inverted row shifting load to one arm while extending the opposite arm.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "One-Arm Australian Pull-up",
                  "Unilateral inverted row pulled with a single arm.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Band-Assisted Pull-up",
                  "Overhand pull-up performed with a resistance band assisting the ascent.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Negative Pull-up",
                  "Controlled eccentric lowering from chin-over-bar to a full dead hang.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Pull-up (Overhand)",
                  "Fundamental vertical pulling exercise with a pronated grip.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Chin-up (Underhand)",
                  "Vertical pulling exercise with a supinated grip increasing bicep involvement.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Neutral-Grip Pull-up",
                  "Pull-up with palms facing each other for balanced lat and brachialis engagement.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Wide Pull-up",
                  "Overhand pull-up with hands wider than shoulder width emphasizing the lats.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "L-Sit Pull-up",
                  "Pull-up performed while holding straight legs locked at 90 degrees.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Chest-to-Bar Pull-up",
                  "Pull-up pulled higher until the chest makes contact with the bar.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Explosive Pull-up",
                  "High-velocity pull-up driving the body rapidly upward past the bar.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "High Pull-up",
                  "Explosive pull-up pulling the lower chest or waist up to bar height.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Archer Pull-up",
                  "Wide pull-up shifting load to one working arm while the other stays straight.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Typewriter Pull-up",
                  "Side-to-side horizontal traverse held at the top position of a wide pull-up.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Assisted One-Arm Pull-up",
                  "One-arm pull-up progression using a band, pulley, or off-hand grip.",
                  Difficulty.ELITE),
              buildExercise(
                  "One-Arm Pull-up",
                  "Full single-arm vertical pull-up performed with a pronated grip.",
                  Difficulty.WORLD_CLASS),
              buildExercise(
                  "One-Arm Chin-up",
                  "Full single-arm vertical pull-up performed with a supinated grip.",
                  Difficulty.WORLD_CLASS),

              // DYNAMIC: MUSCLE-UPS
              buildExercise(
                  "Kipping Muscle-up",
                  "Dynamic bar muscle-up utilizing momentum and a hip drive to clear the bar.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Band-Assisted Muscle-up",
                  "Bar muscle-up transition assisted by a resistance band under the feet or knees.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Bar Muscle-up",
                  "Explosive pull-up transitioning seamlessly into a straight-bar dip above the bar.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Strict Bar Muscle-up",
                  "Bar muscle-up performed with minimal kip and controlled transition strength.",
                  Difficulty.ELITE),
              buildExercise(
                  "Slow Muscle-up",
                  "Ultra-strict slow-tempo muscle-up grinding smoothly through the transition phase.",
                  Difficulty.ELITE),
              buildExercise(
                  "Ring Muscle-up",
                  "Pull-up transitioning to a ring dip using false grip and controlled shoulder roll.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Strict Ring Muscle-up",
                  "Dead-hang strict ring muscle-up performed smoothly with zero swing.",
                  Difficulty.ELITE),

              // DYNAMIC: SKIN THE CAT & FRONT LEVER DYNAMICS
              buildExercise(
                  "Tuck Skin the Cat",
                  "Full rotational shoulder transition on rings or bar performed with knees tucked.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Skin the Cat",
                  "Controlled 360-degree rotation from hang through inverted hang into German hang and back.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "German Hang Pull-out",
                  "Pulling straight from a deep German hang back up through inverted hang.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Tuck Front Lever Raise",
                  "Straight-arm pull lifting a tucked body up to front lever height.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Advanced Tuck Front Lever Raise",
                  "Straight-arm raise lifting an advanced tuck front lever to horizontal.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Front Lever Raise",
                  "Full straight-body straight-arm raise pulling from hang into a front lever.",
                  Difficulty.ELITE),
              buildExercise(
                  "Ice Cream Maker",
                  "Dynamic transition rocking from the top of a pull-up out into a front lever and back.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Tuck Front Lever Row",
                  "Horizontal rowing reps performed while holding a tuck front lever.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Advanced Tuck Front Lever Row",
                  "Rowing reps performed from an advanced tuck front lever position.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Straddle Front Lever Row",
                  "Rowing reps performed horizontally in a straddle front lever.",
                  Difficulty.ELITE),
              buildExercise(
                  "Full Front Lever Row",
                  "Full horizontal front lever rows pulling torso to the bar with a straight body.",
                  Difficulty.WORLD_CLASS),

              // DYNAMIC: CORE & COMPRESSION
              buildExercise(
                  "Crunch",
                  "Basic supine spinal flexion exercise targeting the upper abdominals.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Sit-up",
                  "Full supine trunk flexion bringing the torso up toward the knees.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "V-Up",
                  "Dynamic jackknife exercise lifting straight torso and legs simultaneously into a V.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Russian Twist",
                  "Seated rotational core drill twisting side to side with legs elevated.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Plank to Push-up",
                  "Dynamic transition alternating between forearm plank and high plank.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Ab Wheel Rollout",
                  "Dynamic anti-extension core exercise rolling out to full body extension and pulling back.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Reverse Crunch",
                  "Supine core exercise curling the pelvis upward toward the chest.",
                  Difficulty.FOUNDATION),
              buildExercise(
                  "Leg Raise (Floor)",
                  "Supine exercise raising straight legs up to 90 degrees while keeping lower back grounded.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Hollow Body Rock",
                  "Dynamic rocking motion maintaining a rigid hollow body shape.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Tuck Hanging Knee Raise",
                  "Bar hang exercise pulling bent knees up toward chest height.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Hanging Knee Raise",
                  "Controlled bar hang knee raise curling the pelvis at the top.",
                  Difficulty.BEGINNER),
              buildExercise(
                  "Straight Hanging Leg Raise",
                  "Hanging core raise lifting locked legs up to horizontal (90 degrees).",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Toes-to-Bar",
                  "Full-range hanging leg raise bringing straight toes all the way up to touch the bar.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "L-Sit Leg Raise",
                  "Dynamic hanging raise starting from an L-sit position and pulling up toward the bar.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Windshield Wipers (Tuck)",
                  "Rotational hanging core exercise sweeping tucked knees side to side.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Windshield Wipers (Full)",
                  "Full straight-leg hanging rotational sweep side to side above bar height.",
                  Difficulty.ADVANCED),
              buildExercise(
                  "Dragon Flag Negative",
                  "Slow, controlled eccentric lowering phase of a full straight-body dragon flag.",
                  Difficulty.INTERMEDIATE),
              buildExercise(
                  "Dragon Flag Rep",
                  "Full dynamic dragon flag repetition lowering to horizontal and driving back up.",
                  Difficulty.ADVANCED));

      exercises.forEach(exercise -> log.info("Preloading " + repository.save(exercise)));
    };
  }

  private Exercise buildExercise(String name, String description, Difficulty difficulty) {
    return Exercise.builder().name(name).description(description).difficulty(difficulty).build();
  }

  @Bean
  @Order(3)
  CommandLineRunner initExerciseMuscles(
      ExerciseRepository exerciseRepository,
      MuscleRepository muscleRepository,
      ExerciseMuscleRepository exerciseMuscleRepository) {
    return args -> {
      if (exerciseMuscleRepository.count() > 0) {
        return;
      }
      Map<String, Exercise> exercises =
          exerciseRepository.findAll().stream()
              .collect(Collectors.toMap(Exercise::getName, e -> e));
      Map<String, Muscle> muscles =
          muscleRepository.findAll().stream().collect(Collectors.toMap(Muscle::getName, m -> m));

      List<ExerciseMuscle> mappings = new ArrayList<>();

      // STATIC: CORE BASE
      add(
          mappings,
          exercises,
          muscles,
          "Knee Plank",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Obliques", "Front Delts"),
          List.of("Lower Back", "Serratus Anterior", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Plank",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Obliques", "Front Delts", "Glutes"),
          List.of("Lower Back", "Serratus Anterior", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "High Plank",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs", "Front Delts"),
          List.of("Serratus Anterior", "Triceps", "Glutes"),
          List.of("Lower Back", "Obliques", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Side Plank",
          EngagementType.ISOMETRIC,
          List.of("Obliques"),
          List.of("Upper Abs", "Lower Abs", "Side Delts"),
          List.of("Glutes", "Lower Back", "Front Delts"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Hollow Body Hold",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Hip Flexors"),
          List.of("Obliques", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Hollow Body Hold",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Hip Flexors", "Obliques"),
          List.of("Quads", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Superman Hold",
          EngagementType.ISOMETRIC,
          List.of("Lower Back"),
          List.of("Glutes", "Hamstrings", "Upper Back"),
          List.of("Rear Delts", "Traps"));
      add(
          mappings,
          exercises,
          muscles,
          "Reverse Plank",
          EngagementType.ISOMETRIC,
          List.of("Lower Back", "Glutes"),
          List.of("Hamstrings", "Rear Delts", "Triceps"),
          List.of("Upper Back", "Calves"));

      // STATIC: PUSH, SUPPORT & PLANCHE
      add(
          mappings,
          exercises,
          muscles,
          "Bottom of Push-up Hold",
          EngagementType.ISOMETRIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Elbow Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Upper Abs", "Lower Abs"),
          List.of("Triceps", "Lower Back", "Glutes"),
          List.of("Forearms", "Upper Chest", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Elbow Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Obliques", "Upper Abs"),
          List.of("Triceps", "Lower Back", "Glutes"),
          List.of("Forearms", "Lower Abs", "Side Delts"));
      add(
          mappings,
          exercises,
          muscles,
          "Planche Lean",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Chest", "Triceps", "Upper Abs"),
          List.of("Biceps", "Forearms", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Pseudo Planche Hold",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Chest", "Triceps", "Biceps"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Chest", "Triceps", "Upper Abs", "Lower Abs"),
          List.of("Biceps", "Forearms", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Super Tuck Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Chest", "Triceps", "Lower Abs"),
          List.of("Biceps", "Forearms", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Advanced Tuck Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Lower Back"),
          List.of("Upper Chest", "Triceps", "Upper Abs", "Lower Abs"),
          List.of("Biceps", "Forearms", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Leg Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Lower Back"),
          List.of("Upper Chest", "Triceps", "Glutes", "Upper Abs"),
          List.of("Biceps", "Forearms", "Lower Abs", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Lower Back"),
          List.of("Upper Chest", "Triceps", "Glutes", "Upper Abs", "Lower Abs"),
          List.of("Biceps", "Forearms", "Adductors", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Half-Lay Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Lower Back"),
          List.of("Upper Chest", "Triceps", "Glutes", "Lower Abs"),
          List.of("Biceps", "Forearms", "Upper Abs", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Lower Back"),
          List.of("Upper Chest", "Triceps", "Glutes", "Upper Abs", "Lower Abs"),
          List.of("Biceps", "Forearms", "Quads", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Maltese",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Upper Chest", "Lower Chest"),
          List.of("Biceps", "Serratus Anterior", "Lower Back"),
          List.of("Forearms", "Traps", "Glutes", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Zanetti",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Upper Chest", "Lower Chest"),
          List.of("Biceps", "Serratus Anterior", "Side Delts"),
          List.of("Forearms", "Lower Back", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle One-Arm Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Obliques"),
          List.of("Upper Chest", "Triceps", "Lower Back", "Glutes"),
          List.of("Biceps", "Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Planche",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior", "Obliques"),
          List.of("Upper Chest", "Triceps", "Lower Back", "Glutes"),
          List.of("Biceps", "Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Support Hold",
          EngagementType.ISOMETRIC,
          List.of("Triceps", "Front Delts"),
          List.of("Lower Chest", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Bottom of Dip Hold",
          EngagementType.ISOMETRIC,
          List.of("Lower Chest", "Front Delts"),
          List.of("Triceps", "Serratus Anterior"),
          List.of("Upper Back", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "RTO Support Hold",
          EngagementType.ISOMETRIC,
          List.of("Triceps", "Biceps", "Front Delts"),
          List.of("Lower Chest", "Serratus Anterior", "Upper Back"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Iron Cross",
          EngagementType.ISOMETRIC,
          List.of("Lower Chest", "Lats", "Front Delts"),
          List.of("Biceps", "Side Delts", "Serratus Anterior"),
          List.of("Forearms", "Upper Back", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Inverted Cross",
          EngagementType.ISOMETRIC,
          List.of("Side Delts", "Traps", "Front Delts"),
          List.of("Upper Back", "Serratus Anterior", "Triceps"),
          List.of("Forearms", "Lower Back", "Upper Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Victorian Cross",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Rear Delts", "Upper Back"),
          List.of("Lower Back", "Triceps", "Glutes"),
          List.of("Forearms", "Side Delts", "Upper Abs", "Lower Abs"));

      // STATIC: HANDSTAND & BALANCE
      add(
          mappings,
          exercises,
          muscles,
          "Frog Stand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Triceps"),
          List.of("Forearms", "Upper Chest"),
          List.of("Upper Abs", "Lower Abs", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Crow Pose",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Triceps"),
          List.of("Forearms", "Upper Abs"),
          List.of("Serratus Anterior", "Hip Flexors", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Crane Pose",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Triceps", "Forearms", "Upper Abs"),
          List.of("Lower Abs", "Hip Flexors", "Upper Chest"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Headstand",
          EngagementType.ISOMETRIC,
          List.of("Traps", "Front Delts"),
          List.of("Upper Abs", "Lower Abs"),
          List.of("Triceps", "Lower Back", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Headstand",
          EngagementType.ISOMETRIC,
          List.of("Traps", "Front Delts"),
          List.of("Upper Abs", "Lower Abs", "Glutes"),
          List.of("Lower Back", "Triceps", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Pike Hold",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Triceps", "Traps"),
          List.of("Upper Abs", "Lower Abs", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Elevated Pike Hold",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Handstand (Back to Wall)",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Handstand (Chest to Wall)",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Upper Abs", "Lower Abs"),
          List.of("Forearms", "Glutes", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Lower Abs"),
          List.of("Forearms", "Upper Abs", "Hip Flexors"));
      add(
          mappings,
          exercises,
          muscles,
          "Stag Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Glutes"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Glutes"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "Free Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Forearms"),
          List.of("Upper Abs", "Lower Abs", "Glutes", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Finger-Assisted One-Arm Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Side Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Obliques"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck One-Arm Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Side Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Obliques"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Stag One-Arm Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Side Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Obliques"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle One-Arm Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Side Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Obliques"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Handstand",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Side Delts", "Traps"),
          List.of("Triceps", "Serratus Anterior", "Obliques", "Glutes"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Lower Back"));

      // STATIC: PULL, FRONT LEVER & BACK LEVER
      add(
          mappings,
          exercises,
          muscles,
          "Dead Hang",
          EngagementType.ISOMETRIC,
          List.of("Forearms"),
          List.of("Lats"),
          List.of("Upper Back", "Traps"));
      add(
          mappings,
          exercises,
          muscles,
          "Active Hang",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Forearms"),
          List.of("Upper Back", "Traps"),
          List.of("Rear Delts", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Dead Hang",
          EngagementType.ISOMETRIC,
          List.of("Forearms"),
          List.of("Lats", "Obliques"),
          List.of("Upper Back", "Traps"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Active Hang",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Forearms"),
          List.of("Upper Back", "Obliques", "Traps"),
          List.of("Rear Delts", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "90-Degree Bent-Arm Hang",
          EngagementType.ISOMETRIC,
          List.of("Biceps", "Lats"),
          List.of("Forearms", "Upper Back"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Top of Pull-up Hold",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Forearms", "Rear Delts"),
          List.of("Traps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Hanging Tuck Hold",
          EngagementType.ISOMETRIC,
          List.of("Hip Flexors", "Lower Abs"),
          List.of("Forearms", "Upper Abs"),
          List.of("Lats", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Hanging Leg Hold",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Forearms", "Quads"),
          List.of("Lats", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Inverted Hang",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Forearms"),
          List.of("Upper Abs", "Lower Abs", "Glutes"),
          List.of("Upper Back", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "German Hang",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps"),
          List.of("Upper Chest", "Lower Chest", "Forearms"),
          List.of("Lats", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Back Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps", "Lower Back"),
          List.of("Upper Chest", "Lower Chest", "Upper Abs"),
          List.of("Forearms", "Glutes", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Advanced Tuck Back Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps", "Lower Back"),
          List.of("Upper Chest", "Lower Chest", "Glutes", "Upper Abs"),
          List.of("Forearms", "Lower Abs", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Leg Back Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps", "Lower Back"),
          List.of("Upper Chest", "Glutes", "Upper Abs"),
          List.of("Forearms", "Lower Abs", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Back Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps", "Lower Back"),
          List.of("Upper Chest", "Lower Chest", "Glutes"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "Half-Lay Back Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps", "Lower Back"),
          List.of("Upper Chest", "Lower Chest", "Glutes"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Back Lever",
          EngagementType.ISOMETRIC,
          List.of("Front Delts", "Biceps", "Lower Back"),
          List.of("Upper Chest", "Lower Chest", "Glutes", "Upper Abs"),
          List.of("Forearms", "Lower Abs", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs"),
          List.of("Forearms", "Triceps", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Advanced Tuck Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs", "Lower Back"),
          List.of("Forearms", "Triceps", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Leg Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs", "Glutes"),
          List.of("Forearms", "Triceps", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back", "Rear Delts"),
          List.of("Upper Abs", "Lower Abs", "Lower Back", "Glutes"),
          List.of("Forearms", "Triceps", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "Half-Lay Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back", "Rear Delts"),
          List.of("Upper Abs", "Lower Abs", "Lower Back", "Glutes"),
          List.of("Forearms", "Triceps", "Hamstrings"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back", "Rear Delts"),
          List.of("Upper Abs", "Lower Abs", "Lower Back", "Glutes"),
          List.of("Forearms", "Triceps", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Touch Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back", "Rear Delts"),
          List.of("Biceps", "Upper Abs", "Lower Abs", "Lower Back"),
          List.of("Forearms", "Glutes", "Traps"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Front Lever",
          EngagementType.ISOMETRIC,
          List.of("Lats", "Upper Back", "Obliques"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs", "Lower Back"),
          List.of("Forearms", "Glutes", "Biceps"));

      // STATIC: L-SIT, V-SIT & MANNA
      add(
          mappings,
          exercises,
          muscles,
          "Low L-Sit",
          EngagementType.ISOMETRIC,
          List.of("Hip Flexors", "Lower Abs"),
          List.of("Triceps", "Front Delts"),
          List.of("Serratus Anterior", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck L-Sit",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Triceps", "Front Delts"),
          List.of("Serratus Anterior", "Lats"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Leg L-Sit",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Quads", "Upper Abs", "Triceps"),
          List.of("Front Delts", "Serratus Anterior", "Lats"));
      add(
          mappings,
          exercises,
          muscles,
          "L-Sit",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Quads", "Triceps", "Front Delts"),
          List.of("Serratus Anterior", "Lats"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle L-Sit",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Adductors", "Upper Abs", "Triceps"),
          List.of("Front Delts", "Serratus Anterior", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "V-Sit",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors", "Triceps"),
          List.of("Upper Abs", "Quads", "Rear Delts"),
          List.of("Lats", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "High V-Sit",
          EngagementType.ISOMETRIC,
          List.of("Lower Abs", "Hip Flexors", "Rear Delts"),
          List.of("Upper Abs", "Triceps", "Quads"),
          List.of("Lats", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Manna",
          EngagementType.ISOMETRIC,
          List.of("Rear Delts", "Triceps", "Lower Abs"),
          List.of("Hip Flexors", "Upper Abs", "Upper Back"),
          List.of("Lats", "Lower Back", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Seated Pike Compression Hold",
          EngagementType.ISOMETRIC,
          List.of("Hip Flexors", "Lower Abs"),
          List.of("Quads", "Upper Abs"),
          List.of("Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Seated Straddle Compression Hold",
          EngagementType.ISOMETRIC,
          List.of("Hip Flexors", "Adductors"),
          List.of("Lower Abs", "Quads"),
          List.of("Upper Abs", "Lower Back"));

      // STATIC: DRAGON FLAG & HUMAN FLAG
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Dragon Flag",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Hip Flexors"),
          List.of("Triceps", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Leg Dragon Flag",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Hip Flexors", "Glutes"),
          List.of("Triceps", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Dragon Flag",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Hip Flexors", "Glutes"),
          List.of("Triceps", "Lower Back", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Dragon Flag",
          EngagementType.ISOMETRIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Hip Flexors", "Glutes"),
          List.of("Triceps", "Lower Back", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Human Flag",
          EngagementType.ISOMETRIC,
          List.of("Obliques", "Side Delts"),
          List.of("Lats", "Upper Abs", "Lower Abs"),
          List.of("Triceps", "Forearms", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Leg Human Flag",
          EngagementType.ISOMETRIC,
          List.of("Obliques", "Side Delts"),
          List.of("Lats", "Upper Abs", "Lower Abs", "Glutes"),
          List.of("Triceps", "Forearms", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Human Flag",
          EngagementType.ISOMETRIC,
          List.of("Obliques", "Side Delts"),
          List.of("Lats", "Upper Abs", "Lower Abs", "Glutes"),
          List.of("Triceps", "Forearms", "Lower Back", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Human Flag",
          EngagementType.ISOMETRIC,
          List.of("Obliques", "Side Delts"),
          List.of("Lats", "Upper Abs", "Lower Abs", "Glutes"),
          List.of("Triceps", "Forearms", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Vertical Flag",
          EngagementType.ISOMETRIC,
          List.of("Obliques", "Lats"),
          List.of("Side Delts", "Forearms", "Upper Abs"),
          List.of("Lower Abs", "Glutes", "Upper Back"));

      // DYNAMIC: PUSH-UPS & PLANCHE PUSH-UPS
      add(
          mappings,
          exercises,
          muscles,
          "Scapula Push-up",
          EngagementType.DYNAMIC,
          List.of("Serratus Anterior"),
          List.of("Traps", "Upper Back"),
          List.of("Front Delts", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Wall Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest"),
          List.of("Triceps", "Front Delts"),
          List.of("Upper Abs", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Incline Push-up",
          EngagementType.DYNAMIC,
          List.of("Lower Chest", "Upper Chest"),
          List.of("Triceps", "Front Delts"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Knee Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest"),
          List.of("Triceps", "Front Delts"),
          List.of("Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Negative Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Wide Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest"),
          List.of("Front Delts", "Triceps"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Diamond Push-up",
          EngagementType.DYNAMIC,
          List.of("Triceps"),
          List.of("Upper Chest", "Lower Chest", "Front Delts"),
          List.of("Upper Abs", "Lower Abs", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Tricep Extension (Bodyweight)",
          EngagementType.DYNAMIC,
          List.of("Triceps"),
          List.of("Front Delts"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Tiger Bend Push-up",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Front Delts"),
          List.of("Upper Chest", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Decline Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Front Delts"),
          List.of("Triceps", "Lower Chest", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Archer Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Obliques"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Typewriter Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Front Delts"),
          List.of("Triceps", "Obliques"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Assisted One-Arm Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Obliques"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Obliques", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Clapping Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Ring Push-up",
          EngagementType.DYNAMIC,
          List.of("Upper Chest", "Lower Chest", "Triceps"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Biceps", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Pseudo Planche Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Upper Chest"),
          List.of("Triceps", "Serratus Anterior", "Biceps"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Planche Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Upper Chest", "Serratus Anterior"),
          List.of("Biceps", "Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Planche Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Upper Chest", "Serratus Anterior", "Lower Back"),
          List.of("Biceps", "Forearms", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Planche Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Upper Chest", "Serratus Anterior", "Lower Back"),
          List.of("Biceps", "Forearms", "Glutes", "Upper Abs", "Lower Abs"));

      // DYNAMIC: PIKE PUSH-UPS, HSPU & PRESS TO HANDSTAND
      add(
          mappings,
          exercises,
          muscles,
          "Pike Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps", "Upper Chest"),
          List.of("Serratus Anterior", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Elevated Pike Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Deficit Pike Push-up",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps", "Upper Chest"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Negative Wall HSPU",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Wall HSPU (Back to Wall)",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Wall HSPU (Chest to Wall)",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Glutes", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Deficit Wall HSPU",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps", "Upper Chest"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Free HSPU",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps", "Serratus Anterior"),
          List.of("Forearms", "Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Deep Free HSPU",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Side Delts", "Traps", "Upper Chest"),
          List.of("Forearms", "Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Bent-Arm Press to Handstand",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Triceps"),
          List.of("Traps", "Lower Abs", "Hip Flexors"),
          List.of("Serratus Anterior", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Press to Handstand",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Traps", "Lower Abs"),
          List.of("Hip Flexors", "Serratus Anterior", "Triceps"),
          List.of("Forearms", "Lower Back", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Press to Handstand",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Traps", "Lower Back"),
          List.of("Hip Flexors", "Lower Abs", "Serratus Anterior"),
          List.of("Forearms", "Glutes", "Adductors"));
      add(
          mappings,
          exercises,
          muscles,
          "Pike Press to Handstand",
          EngagementType.DYNAMIC,
          List.of("Front Delts", "Traps", "Lower Back"),
          List.of("Hip Flexors", "Lower Abs", "Serratus Anterior"),
          List.of("Forearms", "Glutes", "Hamstrings"));

      // DYNAMIC: DIPS
      add(
          mappings,
          exercises,
          muscles,
          "Bench Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps"),
          List.of("Front Delts", "Lower Chest"),
          List.of("Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Negative Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Lower Chest"),
          List.of("Front Delts"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Band-Assisted Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Lower Chest"),
          List.of("Front Delts"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Lower Chest"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Forward-Leaning Dip",
          EngagementType.DYNAMIC,
          List.of("Lower Chest", "Front Delts"),
          List.of("Triceps", "Upper Chest"),
          List.of("Serratus Anterior", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Weighted Dip",
          EngagementType.DYNAMIC,
          List.of("Lower Chest", "Triceps"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Upper Abs", "Lower Abs", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Ring Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Lower Chest"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Biceps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "RTO Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Lower Chest", "Front Delts"),
          List.of("Biceps", "Serratus Anterior"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Straight Bar Dip",
          EngagementType.DYNAMIC,
          List.of("Lower Chest", "Triceps"),
          List.of("Front Delts", "Upper Abs"),
          List.of("Lats", "Lower Abs", "Forearms"));
      add(
          mappings,
          exercises,
          muscles,
          "Korean Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Front Delts"),
          List.of("Lower Chest", "Upper Back"),
          List.of("Glutes", "Lower Back", "Forearms"));
      add(
          mappings,
          exercises,
          muscles,
          "Russian Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Front Delts"),
          List.of("Lower Chest", "Lats"),
          List.of("Upper Abs", "Lower Abs", "Forearms"));
      add(
          mappings,
          exercises,
          muscles,
          "Impossible Dip",
          EngagementType.DYNAMIC,
          List.of("Triceps"),
          List.of("Front Delts", "Forearms"),
          List.of("Lats", "Upper Abs", "Lower Abs"));

      // DYNAMIC: PULL-UPS & AUSTRALIAN PULL-UPS
      add(
          mappings,
          exercises,
          muscles,
          "Scapula Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Traps"),
          List.of("Upper Back", "Forearms"),
          List.of("Rear Delts", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Incline Australian Pull-up",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Glutes", "Lower Back", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Australian Pull-up (Overhand)",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Lower Back", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Australian Pull-up (Underhand)",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Rear Delts", "Forearms"),
          List.of("Lower Back", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Australian Pull-up (Wide)",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Rear Delts"),
          List.of("Lats", "Traps", "Biceps"),
          List.of("Forearms", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Ring Row",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Lower Back", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Elevated Australian Pull-up",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Lower Back", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Archer Australian Pull-up",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Obliques"),
          List.of("Forearms", "Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Australian Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back", "Obliques"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Lower Back", "Glutes", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Band-Assisted Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Biceps", "Forearms"),
          List.of("Rear Delts", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Negative Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Forearms", "Rear Delts"),
          List.of("Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Pull-up (Overhand)",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Biceps", "Forearms", "Rear Delts"),
          List.of("Traps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Chin-up (Underhand)",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Forearms"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Neutral-Grip Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Forearms", "Rear Delts"),
          List.of("Traps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Wide Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Rear Delts", "Biceps", "Forearms"),
          List.of("Traps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "L-Sit Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Lower Abs", "Hip Flexors"),
          List.of("Biceps", "Upper Back", "Upper Abs"),
          List.of("Forearms", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Chest-to-Bar Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Traps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Explosive Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Biceps", "Forearms", "Rear Delts"),
          List.of("Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "High Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Biceps", "Forearms", "Rear Delts"),
          List.of("Triceps", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Archer Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Rear Delts", "Forearms"),
          List.of("Obliques", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Typewriter Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Rear Delts", "Forearms"),
          List.of("Obliques", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Assisted One-Arm Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps"),
          List.of("Upper Back", "Forearms", "Rear Delts"),
          List.of("Obliques", "Upper Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Pull-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps", "Forearms"),
          List.of("Upper Back", "Rear Delts", "Obliques"),
          List.of("Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "One-Arm Chin-up",
          EngagementType.DYNAMIC,
          List.of("Biceps", "Lats", "Forearms"),
          List.of("Upper Back", "Obliques"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs"));

      // DYNAMIC: MUSCLE-UPS
      add(
          mappings,
          exercises,
          muscles,
          "Kipping Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Triceps"),
          List.of("Lower Chest", "Biceps", "Front Delts", "Hip Flexors"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Band-Assisted Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Triceps"),
          List.of("Lower Chest", "Biceps", "Front Delts"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Bar Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Triceps", "Lower Chest"),
          List.of("Upper Back", "Biceps", "Front Delts"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Strict Bar Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Triceps", "Lower Chest"),
          List.of("Upper Back", "Biceps", "Front Delts"),
          List.of("Forearms", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Slow Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Biceps", "Triceps"),
          List.of("Lower Chest", "Front Delts", "Forearms"),
          List.of("Upper Back", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Ring Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Triceps", "Lower Chest"),
          List.of("Biceps", "Front Delts", "Forearms"),
          List.of("Upper Back", "Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Strict Ring Muscle-up",
          EngagementType.DYNAMIC,
          List.of("Lats", "Triceps", "Lower Chest"),
          List.of("Biceps", "Front Delts", "Forearms"),
          List.of("Upper Back", "Upper Abs", "Lower Abs"));

      // DYNAMIC: SKIN THE CAT & FRONT LEVER DYNAMICS
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Skin the Cat",
          EngagementType.DYNAMIC,
          List.of("Lats", "Front Delts"),
          List.of("Upper Abs", "Lower Abs", "Biceps"),
          List.of("Forearms", "Upper Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Skin the Cat",
          EngagementType.DYNAMIC,
          List.of("Lats", "Front Delts"),
          List.of("Upper Abs", "Lower Abs", "Biceps"),
          List.of("Forearms", "Upper Back", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "German Hang Pull-out",
          EngagementType.DYNAMIC,
          List.of("Lats", "Front Delts"),
          List.of("Biceps", "Upper Chest", "Upper Abs"),
          List.of("Forearms", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Front Lever Raise",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs"),
          List.of("Forearms", "Triceps"));
      add(
          mappings,
          exercises,
          muscles,
          "Advanced Tuck Front Lever Raise",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Rear Delts", "Upper Abs", "Lower Abs", "Lower Back"),
          List.of("Forearms", "Triceps"));
      add(
          mappings,
          exercises,
          muscles,
          "Front Lever Raise",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back", "Rear Delts"),
          List.of("Upper Abs", "Lower Abs", "Lower Back"),
          List.of("Forearms", "Triceps", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Ice Cream Maker",
          EngagementType.DYNAMIC,
          List.of("Lats", "Upper Back"),
          List.of("Biceps", "Rear Delts", "Upper Abs"),
          List.of("Forearms", "Lower Abs", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Front Lever Row",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Upper Abs", "Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Advanced Tuck Front Lever Row",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Upper Abs", "Lower Abs", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Straddle Front Lever Row",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats"),
          List.of("Biceps", "Rear Delts", "Forearms"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Full Front Lever Row",
          EngagementType.DYNAMIC,
          List.of("Upper Back", "Lats", "Rear Delts"),
          List.of("Biceps", "Forearms", "Lower Back"),
          List.of("Upper Abs", "Lower Abs", "Glutes"));

      // DYNAMIC: CORE & COMPRESSION
      add(
          mappings,
          exercises,
          muscles,
          "Crunch",
          EngagementType.DYNAMIC,
          List.of("Upper Abs"),
          List.of("Lower Abs"),
          List.of("Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Sit-up",
          EngagementType.DYNAMIC,
          List.of("Upper Abs", "Hip Flexors"),
          List.of("Lower Abs"),
          List.of("Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "V-Up",
          EngagementType.DYNAMIC,
          List.of("Upper Abs", "Lower Abs", "Hip Flexors"),
          List.of("Quads"),
          List.of("Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Russian Twist",
          EngagementType.DYNAMIC,
          List.of("Obliques"),
          List.of("Upper Abs", "Hip Flexors"),
          List.of("Lower Abs"));
      add(
          mappings,
          exercises,
          muscles,
          "Plank to Push-up",
          EngagementType.DYNAMIC,
          List.of("Triceps", "Upper Abs", "Lower Abs"),
          List.of("Front Delts", "Serratus Anterior"),
          List.of("Obliques", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Ab Wheel Rollout",
          EngagementType.DYNAMIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Front Delts", "Serratus Anterior"),
          List.of("Lower Back", "Glutes"));
      add(
          mappings,
          exercises,
          muscles,
          "Reverse Crunch",
          EngagementType.DYNAMIC,
          List.of("Lower Abs"),
          List.of("Upper Abs", "Hip Flexors"),
          List.of("Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Leg Raise (Floor)",
          EngagementType.DYNAMIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Quads"),
          List.of("Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Hollow Body Rock",
          EngagementType.DYNAMIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Hip Flexors", "Obliques"),
          List.of("Quads", "Serratus Anterior"));
      add(
          mappings,
          exercises,
          muscles,
          "Tuck Hanging Knee Raise",
          EngagementType.DYNAMIC,
          List.of("Hip Flexors", "Lower Abs"),
          List.of("Forearms", "Upper Abs"),
          List.of("Lats"));
      add(
          mappings,
          exercises,
          muscles,
          "Hanging Knee Raise",
          EngagementType.DYNAMIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Forearms"),
          List.of("Lats", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Straight Hanging Leg Raise",
          EngagementType.DYNAMIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Forearms", "Quads"),
          List.of("Lats", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Toes-to-Bar",
          EngagementType.DYNAMIC,
          List.of("Lower Abs", "Upper Abs", "Hip Flexors"),
          List.of("Lats", "Forearms"),
          List.of("Quads", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "L-Sit Leg Raise",
          EngagementType.DYNAMIC,
          List.of("Lower Abs", "Hip Flexors"),
          List.of("Upper Abs", "Lats", "Forearms"),
          List.of("Quads", "Obliques"));
      add(
          mappings,
          exercises,
          muscles,
          "Windshield Wipers (Tuck)",
          EngagementType.DYNAMIC,
          List.of("Obliques", "Lower Abs"),
          List.of("Upper Abs", "Lats", "Forearms"),
          List.of("Hip Flexors"));
      add(
          mappings,
          exercises,
          muscles,
          "Windshield Wipers (Full)",
          EngagementType.DYNAMIC,
          List.of("Obliques", "Lower Abs"),
          List.of("Upper Abs", "Lats", "Forearms"),
          List.of("Hip Flexors", "Quads"));
      add(
          mappings,
          exercises,
          muscles,
          "Dragon Flag Negative",
          EngagementType.DYNAMIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Hip Flexors", "Glutes"),
          List.of("Triceps", "Lower Back"));
      add(
          mappings,
          exercises,
          muscles,
          "Dragon Flag Rep",
          EngagementType.DYNAMIC,
          List.of("Upper Abs", "Lower Abs"),
          List.of("Lats", "Hip Flexors", "Glutes"),
          List.of("Triceps", "Lower Back"));

      exerciseMuscleRepository.saveAll(mappings);
      log.info("Preloaded {} exercise-muscle mappings", mappings.size());
    };
  }

  private void add(
      List<ExerciseMuscle> target,
      Map<String, Exercise> exercises,
      Map<String, Muscle> muscles,
      String exerciseName,
      EngagementType engagementType,
      List<String> primary,
      List<String> secondary,
      List<String> stabilizers) {
    Exercise exercise =
        Objects.requireNonNull(
            exercises.get(exerciseName), "Missing exercise in DB: " + exerciseName);

    for (String muscleName : primary) {
      target.add(
          buildExerciseMuscle(exercise, muscles, muscleName, engagementType, MuscleRole.PRIMARY));
    }
    for (String muscleName : secondary) {
      target.add(
          buildExerciseMuscle(exercise, muscles, muscleName, engagementType, MuscleRole.SECONDARY));
    }
    for (String muscleName : stabilizers) {
      target.add(
          buildExerciseMuscle(
              exercise, muscles, muscleName, engagementType, MuscleRole.STABILIZER));
    }
  }

  private ExerciseMuscle buildExerciseMuscle(
      Exercise exercise,
      Map<String, Muscle> muscles,
      String muscleName,
      EngagementType engagementType,
      MuscleRole role) {
    Muscle muscle =
        Objects.requireNonNull(muscles.get(muscleName), "Missing muscle in DB: " + muscleName);
    return new ExerciseMuscle(null, engagementType, role, exercise, muscle);
  }

  @Bean
  @Order(4)
  CommandLineRunner initExerciseProgressions(
      ExerciseRepository exerciseRepository, ExerciseProgressionRepository progressionRepository) {
    return args -> {
      if (progressionRepository.count() > 0) {
        return;
      }
      Map<String, Exercise> exercises =
          exerciseRepository.findAll().stream()
              .collect(Collectors.toMap(Exercise::getName, e -> e));

      List<ExerciseProgression> progressions = new ArrayList<>();

      // STATIC: CORE BASE
      linkChain(progressions, exercises, "Knee Plank", "Plank", "High Plank");
      link(progressions, exercises, "Plank", "Side Plank");
      linkChain(progressions, exercises, "Plank", "Tuck Hollow Body Hold", "Hollow Body Hold");
      link(progressions, exercises, "Superman Hold", "Reverse Plank");

      // STATIC: PUSH, SUPPORT & PLANCHE
      linkChain(
          progressions,
          exercises,
          "High Plank",
          "Bottom of Push-up Hold",
          "Elbow Lever",
          "One-Arm Elbow Lever");
      linkChain(
          progressions,
          exercises,
          "High Plank",
          "Planche Lean",
          "Pseudo Planche Hold",
          "Tuck Planche",
          "Super Tuck Planche",
          "Advanced Tuck Planche",
          "One-Leg Planche",
          "Straddle Planche",
          "Half-Lay Planche",
          "Full Planche",
          "Maltese",
          "Zanetti");
      linkChain(
          progressions, exercises, "Full Planche", "Straddle One-Arm Planche", "One-Arm Planche");
      linkChain(
          progressions,
          exercises,
          "High Plank",
          "Support Hold",
          "Bottom of Dip Hold",
          "RTO Support Hold",
          "Iron Cross",
          "Inverted Cross");
      link(progressions, exercises, "Iron Cross", "Victorian Cross");

      // STATIC: HANDSTAND & BALANCE
      linkChain(
          progressions,
          exercises,
          "High Plank",
          "Frog Stand",
          "Crow Pose",
          "Crane Pose",
          "Tuck Headstand",
          "Headstand",
          "Handstand (Back to Wall)",
          "Handstand (Chest to Wall)",
          "Free Handstand",
          "Finger-Assisted One-Arm Handstand",
          "One-Arm Handstand");
      linkChain(
          progressions, exercises, "Pike Hold", "Elevated Pike Hold", "Handstand (Back to Wall)");
      linkChain(
          progressions,
          exercises,
          "Handstand (Chest to Wall)",
          "Tuck Handstand",
          "Tuck One-Arm Handstand",
          "One-Arm Handstand");
      linkChain(
          progressions,
          exercises,
          "Handstand (Chest to Wall)",
          "Stag Handstand",
          "Stag One-Arm Handstand",
          "One-Arm Handstand");
      linkChain(
          progressions,
          exercises,
          "Handstand (Chest to Wall)",
          "Straddle Handstand",
          "Straddle One-Arm Handstand",
          "One-Arm Handstand");

      // STATIC: PULL, FRONT LEVER & BACK LEVER
      linkChain(
          progressions,
          exercises,
          "Dead Hang",
          "Active Hang",
          "90-Degree Bent-Arm Hang",
          "Top of Pull-up Hold");
      linkChain(
          progressions,
          exercises,
          "Dead Hang",
          "One-Arm Dead Hang",
          "One-Arm Active Hang",
          "One-Arm Front Lever");
      linkChain(progressions, exercises, "Dead Hang", "Hanging Tuck Hold", "Hanging Leg Hold");
      linkChain(progressions, exercises, "Hanging Tuck Hold", "Inverted Hang", "German Hang");
      linkChain(
          progressions,
          exercises,
          "Inverted Hang",
          "Tuck Back Lever",
          "Advanced Tuck Back Lever",
          "One-Leg Back Lever",
          "Straddle Back Lever",
          "Half-Lay Back Lever",
          "Full Back Lever");
      linkChain(
          progressions,
          exercises,
          "Inverted Hang",
          "Tuck Front Lever",
          "Advanced Tuck Front Lever",
          "One-Leg Front Lever",
          "Straddle Front Lever",
          "Half-Lay Front Lever",
          "Full Front Lever",
          "Touch Front Lever");
      link(progressions, exercises, "Full Front Lever", "One-Arm Front Lever");

      // STATIC: L-SIT, V-SIT & MANNA
      linkChain(
          progressions,
          exercises,
          "Support Hold",
          "Low L-Sit",
          "Tuck L-Sit",
          "One-Leg L-Sit",
          "L-Sit",
          "Straddle L-Sit",
          "V-Sit",
          "High V-Sit",
          "Manna");
      link(progressions, exercises, "Seated Pike Compression Hold", "L-Sit");
      link(progressions, exercises, "Seated Straddle Compression Hold", "Straddle L-Sit");

      // STATIC: DRAGON FLAG & HUMAN FLAG
      linkChain(
          progressions,
          exercises,
          "Hollow Body Hold",
          "Tuck Dragon Flag",
          "One-Leg Dragon Flag",
          "Straddle Dragon Flag",
          "Full Dragon Flag");
      linkChain(
          progressions,
          exercises,
          "Side Plank",
          "Tuck Human Flag",
          "One-Leg Human Flag",
          "Straddle Human Flag",
          "Full Human Flag",
          "Vertical Flag");

      // DYNAMIC: PUSH-UPS & PLANCHE PUSH-UPS
      linkChain(
          progressions,
          exercises,
          "Scapula Push-up",
          "Wall Push-up",
          "Incline Push-up",
          "Knee Push-up",
          "Negative Push-up",
          "Push-up");
      link(progressions, exercises, "Push-up", "Wide Push-up");
      linkChain(
          progressions,
          exercises,
          "Push-up",
          "Diamond Push-up",
          "Tricep Extension (Bodyweight)",
          "Tiger Bend Push-up");
      linkChain(
          progressions,
          exercises,
          "Push-up",
          "Decline Push-up",
          "Archer Push-up",
          "Typewriter Push-up",
          "Assisted One-Arm Push-up",
          "One-Arm Push-up");
      link(progressions, exercises, "Push-up", "Clapping Push-up");
      link(progressions, exercises, "Push-up", "Ring Push-up");
      linkChain(
          progressions,
          exercises,
          "Push-up",
          "Pseudo Planche Push-up",
          "Tuck Planche Push-up",
          "Straddle Planche Push-up",
          "Full Planche Push-up");

      // DYNAMIC: PIKE PUSH-UPS, HSPU & PRESS TO HANDSTAND
      linkChain(
          progressions,
          exercises,
          "Pike Push-up",
          "Elevated Pike Push-up",
          "Deficit Pike Push-up",
          "Negative Wall HSPU",
          "Wall HSPU (Back to Wall)",
          "Wall HSPU (Chest to Wall)",
          "Deficit Wall HSPU",
          "Free HSPU",
          "Deep Free HSPU");
      linkChain(
          progressions,
          exercises,
          "Deficit Pike Push-up",
          "Bent-Arm Press to Handstand",
          "Tuck Press to Handstand",
          "Straddle Press to Handstand",
          "Pike Press to Handstand");

      // DYNAMIC: DIPS
      linkChain(progressions, exercises, "Bench Dip", "Negative Dip", "Band-Assisted Dip", "Dip");
      linkChain(progressions, exercises, "Dip", "Forward-Leaning Dip", "Weighted Dip");
      linkChain(progressions, exercises, "Dip", "Ring Dip", "RTO Dip");
      linkChain(
          progressions,
          exercises,
          "Dip",
          "Straight Bar Dip",
          "Korean Dip",
          "Russian Dip",
          "Impossible Dip");

      // DYNAMIC: PULL-UPS & AUSTRALIAN PULL-UPS
      linkChain(
          progressions,
          exercises,
          "Scapula Pull-up",
          "Incline Australian Pull-up",
          "Australian Pull-up (Overhand)",
          "Elevated Australian Pull-up",
          "Archer Australian Pull-up",
          "One-Arm Australian Pull-up");
      link(
          progressions,
          exercises,
          "Australian Pull-up (Overhand)",
          "Australian Pull-up (Underhand)");
      link(progressions, exercises, "Australian Pull-up (Overhand)", "Australian Pull-up (Wide)");
      link(progressions, exercises, "Australian Pull-up (Overhand)", "Ring Row");
      linkChain(
          progressions,
          exercises,
          "Scapula Pull-up",
          "Band-Assisted Pull-up",
          "Negative Pull-up",
          "Pull-up (Overhand)");
      linkChain(
          progressions, exercises, "Pull-up (Overhand)", "Chin-up (Underhand)", "One-Arm Chin-up");
      link(progressions, exercises, "Pull-up (Overhand)", "Neutral-Grip Pull-up");
      linkChain(
          progressions,
          exercises,
          "Pull-up (Overhand)",
          "Wide Pull-up",
          "Archer Pull-up",
          "Typewriter Pull-up",
          "Assisted One-Arm Pull-up",
          "One-Arm Pull-up");
      link(progressions, exercises, "Pull-up (Overhand)", "L-Sit Pull-up");
      linkChain(
          progressions,
          exercises,
          "Pull-up (Overhand)",
          "Chest-to-Bar Pull-up",
          "Explosive Pull-up",
          "High Pull-up");

      // DYNAMIC: MUSCLE-UPS
      linkChain(
          progressions,
          exercises,
          "High Pull-up",
          "Kipping Muscle-up",
          "Band-Assisted Muscle-up",
          "Bar Muscle-up",
          "Strict Bar Muscle-up",
          "Slow Muscle-up");
      linkChain(
          progressions, exercises, "Bar Muscle-up", "Ring Muscle-up", "Strict Ring Muscle-up");

      // DYNAMIC: SKIN THE CAT & FRONT LEVER DYNAMICS
      linkChain(
          progressions, exercises, "Tuck Skin the Cat", "Skin the Cat", "German Hang Pull-out");
      linkChain(
          progressions,
          exercises,
          "Tuck Front Lever Raise",
          "Advanced Tuck Front Lever Raise",
          "Front Lever Raise",
          "Ice Cream Maker");
      linkChain(
          progressions,
          exercises,
          "Tuck Front Lever Row",
          "Advanced Tuck Front Lever Row",
          "Straddle Front Lever Row",
          "Full Front Lever Row");

      // DYNAMIC: CORE & COMPRESSION
      linkChain(progressions, exercises, "Crunch", "Sit-up", "V-Up");
      link(progressions, exercises, "Sit-up", "Russian Twist");
      link(progressions, exercises, "Plank to Push-up", "Ab Wheel Rollout");
      linkChain(progressions, exercises, "Reverse Crunch", "Leg Raise (Floor)", "Hollow Body Rock");
      linkChain(
          progressions,
          exercises,
          "Tuck Hanging Knee Raise",
          "Hanging Knee Raise",
          "Straight Hanging Leg Raise",
          "Toes-to-Bar",
          "L-Sit Leg Raise");
      linkChain(
          progressions,
          exercises,
          "Hanging Knee Raise",
          "Windshield Wipers (Tuck)",
          "Windshield Wipers (Full)");
      link(progressions, exercises, "Dragon Flag Negative", "Dragon Flag Rep");

      progressionRepository.saveAll(progressions);
      log.info("Preloaded {} exercise progressions", progressions.size());
    };
  }

  private void linkChain(
      List<ExerciseProgression> target, Map<String, Exercise> exercises, String... chain) {
    for (int i = 0; i < chain.length - 1; i++) {
      link(target, exercises, chain[i], chain[i + 1]);
    }
  }

  private void link(
      List<ExerciseProgression> target,
      Map<String, Exercise> exercises,
      String parentName,
      String childName) {
    Exercise parent =
        Objects.requireNonNull(
            exercises.get(parentName), "Missing parent exercise in DB: " + parentName);
    Exercise child =
        Objects.requireNonNull(
            exercises.get(childName), "Missing child exercise in DB: " + childName);
    target.add(new ExerciseProgression(null, child, parent));
  }
}
