package com.heavyandbrief.app.domain.model

enum class WorkoutType(val label: String, val shortCode: String, val subtitle: String) {
    A(
        label = "Workout A",
        shortCode = "A",
        subtitle = "Upper Push • Pull • Unilateral Legs"
    ),
    B(
        label = "Workout B",
        shortCode = "B",
        subtitle = "Posterior Chain • Overhead • Back"
    );

    fun opposite(): WorkoutType = if (this == A) B else A
}

enum class AnimationId {
    ARM_CIRCLES,
    TORSO_TWISTS_HINGES,
    REVERSE_LUNGES,
    SCAPULAR_WALL_SLIDES,
    INCLINE_BENCH_PRESS,
    SINGLE_ARM_ROW,
    BULGARIAN_SPLIT_SQUAT,
    LATERAL_RAISE,
    ROMANIAN_DEADLIFT,
    OVERHEAD_PRESS,
    PULL_UP_OR_INCLINE_ROW,
    HAMMER_CURL
}

enum class EffortQuality(val label: String, val shortLabel: String) {
    SOLID_FORM("Solid Form", "Solid"),
    ONE_TO_TWO_RIR("1–2 RIR", "1–2 RIR"),
    TECH_FAILURE("Tech Failure", "Failure")
}

enum class SetKind {
    WARM_UP,
    WORKING,
    DROP_SET
}

data class WarmUpDrill(
    val id: String,
    val title: String,
    val durationSeconds: Int,
    val purpose: String,
    val cues: List<String>,
    val animationId: AnimationId
)

data class ExerciseDefinition(
    val id: String,
    val name: String,
    val shortName: String,
    val workoutType: WorkoutType,
    val orderIndex: Int,
    val musclesWorked: String,
    val angleOrSetup: String,
    val defaultWorkingWeightLbs: Double,
    val workingSets: Int,
    val minReps: Int,
    val maxReps: Int,
    val perSide: Boolean,
    val restSeconds: Int,
    val hasWarmUpSet: Boolean,
    val isOptionalFinisher: Boolean = false,
    val supportsDropSet: Boolean = false,
    val supportsBodyweight: Boolean = false,
    val formCues: List<String>,
    val animationId: AnimationId
) {
    val repRangeLabel: String
        get() = "$minReps–$maxReps reps" + if (perSide) "/side" else ""
}

sealed interface WorkoutStep {
    val stepKey: String

    data class GeneralWarmUp(
        val drill: WarmUpDrill,
        val drillIndex: Int,
        val totalDrills: Int
    ) : WorkoutStep {
        override val stepKey: String = "warmup_${drill.id}"
    }

    data class ExerciseSet(
        val exercise: ExerciseDefinition,
        val setKind: SetKind,
        val setNumber: Int,
        val totalSetsOfKind: Int,
        val targetWeightLbs: Double,
        val targetMinReps: Int,
        val targetMaxReps: Int,
        val restAfterSeconds: Int,
        val justLeveledUp: Boolean = false,
        val triggerDropSetImmediately: Boolean = false
    ) : WorkoutStep {
        override val stepKey: String = "${exercise.id}_${setKind.name}_$setNumber"
    }
}

object ExerciseCatalog {
    val generalWarmUpDrills: List<WarmUpDrill> = listOf(
        WarmUpDrill(
            id = "arm_circles",
            title = "Arm Circles & Shoulder Rolls",
            durationSeconds = 30,
            purpose = "Lubricates shoulder capsules before pressing and rowing.",
            cues = listOf(
                "15s controlled forward circles, then 15s backward",
                "Keep ribs down and neck relaxed—don't shrug up",
                "Finish with 5 slow, sweeping shoulder rolls"
            ),
            animationId = AnimationId.ARM_CIRCLES
        ),
        WarmUpDrill(
            id = "torso_twists",
            title = "Torso Twists & Hip Hinges",
            durationSeconds = 30,
            purpose = "Warms thoracic spine and lengthens hamstrings.",
            cues = listOf(
                "Alternate 2 gentle torso rotations with 1 hip hinge",
                "Push hips straight back while keeping spine neutral",
                "Exhale into the twist and keep weight in mid-foot"
            ),
            animationId = AnimationId.TORSO_TWISTS_HINGES
        ),
        WarmUpDrill(
            id = "reverse_lunges",
            title = "Bodyweight Reverse Lunges",
            durationSeconds = 30,
            purpose = "Opens hip flexors and wakes up glutes and quads.",
            cues = listOf(
                "Step back softly and hover the rear knee off the floor",
                "Drive firmly through the front heel to stand tall",
                "Alternate legs at a smooth, rhythmic pace"
            ),
            animationId = AnimationId.REVERSE_LUNGES
        ),
        WarmUpDrill(
            id = "scapular_slides",
            title = "Band Pull-Aparts / Wall Slides",
            durationSeconds = 30,
            purpose = "Activates upper back, traps, and rear delts.",
            cues = listOf(
                "Squeeze shoulder blades down and back on every rep",
                "Keep elbows and wrists gliding close to the wall",
                "Pause 1 second at peak contraction before lowering"
            ),
            animationId = AnimationId.SCAPULAR_WALL_SLIDES
        )
    )

    val allExercises: List<ExerciseDefinition> = listOf(
        // WORKOUT A
        ExerciseDefinition(
            id = "incline_db_bench",
            name = "Incline Dumbbell Bench Press",
            shortName = "Incline Bench",
            workoutType = WorkoutType.A,
            orderIndex = 1,
            musclesWorked = "Upper chest, front delts, triceps",
            angleOrSetup = "30°–45° bench angle",
            defaultWorkingWeightLbs = 20.0,
            workingSets = 2,
            minReps = 5,
            maxReps = 8,
            perSide = false,
            restSeconds = 150,
            hasWarmUpSet = true,
            supportsDropSet = true,
            formCues = listOf(
                "Tuck elbows ~45° from torso—never flared straight out",
                "Lower dumbbells smoothly for 2s to upper chest stretch",
                "Drive up and slightly inward without clanging bells"
            ),
            animationId = AnimationId.INCLINE_BENCH_PRESS
        ),
        ExerciseDefinition(
            id = "single_arm_db_row",
            name = "Single-Arm Dumbbell Row",
            shortName = "Single-Arm Row",
            workoutType = WorkoutType.A,
            orderIndex = 2,
            musclesWorked = "Lats, mid-back, rear delts, biceps",
            angleOrSetup = "Bench-supported • Flat back",
            defaultWorkingWeightLbs = 20.0,
            workingSets = 2,
            minReps = 6,
            maxReps = 8,
            perSide = true,
            restSeconds = 90,
            hasWarmUpSet = true,
            supportsDropSet = true,
            formCues = listOf(
                "Brace free hand on bench and keep shoulders square",
                "Pull elbow back toward your hip, not straight up",
                "Squeeze lat for 1s at top, then lower to full stretch"
            ),
            animationId = AnimationId.SINGLE_ARM_ROW
        ),
        ExerciseDefinition(
            id = "bulgarian_split_squat",
            name = "Dumbbell Bulgarian Split Squat",
            shortName = "Split Squat",
            workoutType = WorkoutType.A,
            orderIndex = 3,
            musclesWorked = "Quads, glutes, hamstrings, core stability",
            angleOrSetup = "Rear foot elevated on bench",
            defaultWorkingWeightLbs = 10.0,
            workingSets = 2,
            minReps = 6,
            maxReps = 8,
            perSide = true,
            restSeconds = 120,
            hasWarmUpSet = false,
            formCues = listOf(
                "Keep a slight forward torso lean for glute & quad drive",
                "Lower straight down until front thigh is near parallel",
                "Press through mid-foot and keep front knee tracking toes"
            ),
            animationId = AnimationId.BULGARIAN_SPLIT_SQUAT
        ),
        ExerciseDefinition(
            id = "lateral_raise",
            name = "Dumbbell Lateral Raise",
            shortName = "Lateral Raise",
            workoutType = WorkoutType.A,
            orderIndex = 4,
            musclesWorked = "Side delts",
            angleOrSetup = "Optional Finisher • Standing",
            defaultWorkingWeightLbs = 5.0,
            workingSets = 2,
            minReps = 10,
            maxReps = 12,
            perSide = false,
            restSeconds = 60,
            hasWarmUpSet = false,
            isOptionalFinisher = true,
            formCues = listOf(
                "Lead slightly with elbows in a soft 15° scapular plane",
                "Raise to shoulder height only—keep traps relaxed",
                "Control a slow 2–3s descent without swinging hips"
            ),
            animationId = AnimationId.LATERAL_RAISE
        ),

        // WORKOUT B
        ExerciseDefinition(
            id = "db_rdl",
            name = "Dumbbell Romanian Deadlift",
            shortName = "DB RDL",
            workoutType = WorkoutType.B,
            orderIndex = 1,
            musclesWorked = "Hamstrings, glutes, lower back, grip",
            angleOrSetup = "Standing • Soft knee bend",
            defaultWorkingWeightLbs = 20.0,
            workingSets = 2,
            minReps = 6,
            maxReps = 8,
            perSide = false,
            restSeconds = 150,
            hasWarmUpSet = true,
            formCues = listOf(
                "Slide dumbbells close down thighs as hips push back",
                "Maintain a neutral spine—stop once hamstrings stretch",
                "Drive hips forward to lockout without over-arching"
            ),
            animationId = AnimationId.ROMANIAN_DEADLIFT
        ),
        ExerciseDefinition(
            id = "seated_db_ohp",
            name = "Seated Dumbbell Overhead Press",
            shortName = "Overhead Press",
            workoutType = WorkoutType.B,
            orderIndex = 2,
            musclesWorked = "Shoulders, triceps, upper chest",
            angleOrSetup = "High-incline or upright bench",
            defaultWorkingWeightLbs = 15.0,
            workingSets = 2,
            minReps = 5,
            maxReps = 8,
            perSide = false,
            restSeconds = 150,
            hasWarmUpSet = true,
            supportsDropSet = true,
            formCues = listOf(
                "Keep core braced and lower back lightly against pad",
                "Press forearms straight up slightly in front of ears",
                "Lower dumbbells to ear level with elbows slightly tucked"
            ),
            animationId = AnimationId.OVERHEAD_PRESS
        ),
        ExerciseDefinition(
            id = "pull_up_or_incline_row",
            name = "Pull-Ups (or Incline Row)",
            shortName = "Pull-Ups / Row",
            workoutType = WorkoutType.B,
            orderIndex = 3,
            musclesWorked = "Lats, upper back, biceps",
            angleOrSetup = "Bar pull-ups or chest-supported DB row",
            defaultWorkingWeightLbs = 15.0,
            workingSets = 2,
            minReps = 5,
            maxReps = 8,
            perSide = false,
            restSeconds = 120,
            hasWarmUpSet = false,
            supportsDropSet = true,
            supportsBodyweight = true,
            formCues = listOf(
                "Initiate by pulling shoulder blades down before elbows",
                "Drive chest toward bar (or squeeze elbows past ribs)",
                "Lower with control for 2s to full arm extension"
            ),
            animationId = AnimationId.PULL_UP_OR_INCLINE_ROW
        ),
        ExerciseDefinition(
            id = "hammer_curl",
            name = "Dumbbell Hammer Curl",
            shortName = "Hammer Curl",
            workoutType = WorkoutType.B,
            orderIndex = 4,
            musclesWorked = "Biceps, brachialis, forearms",
            angleOrSetup = "Optional Finisher • Neutral grip",
            defaultWorkingWeightLbs = 10.0,
            workingSets = 2,
            minReps = 8,
            maxReps = 10,
            perSide = false,
            restSeconds = 60,
            hasWarmUpSet = false,
            isOptionalFinisher = true,
            formCues = listOf(
                "Keep palms facing inward and elbows pinned to sides",
                "Curl smoothly without rocking back or shrugging",
                "Squeeze at the top and lower steadily for 2s"
            ),
            animationId = AnimationId.HAMMER_CURL
        )
    )

    fun exercisesFor(workoutType: WorkoutType, includeFinishers: Boolean): List<ExerciseDefinition> =
        allExercises
            .filter { it.workoutType == workoutType && (includeFinishers || !it.isOptionalFinisher) }
            .sortedBy { it.orderIndex }

    fun findById(id: String): ExerciseDefinition? = allExercises.find { it.id == id }
}
