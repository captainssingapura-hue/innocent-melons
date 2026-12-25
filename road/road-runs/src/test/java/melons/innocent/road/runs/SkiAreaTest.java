package melons.innocent.road.runs;

import melons.innocent.road.standard.ski.SkiRun;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A ski area's design as a graph: a small hill with a hard run and an easy one that come together for their last
 * stretch, and a lift back up. The shared stretch is built to the easier of the two; and what is wrong with a design
 * is said in words.
 */
class SkiAreaTest {

    private static final SkiRun HARD = new SkiRun.Piste(SkiRun.Grade.ADVANCED);
    private static final SkiRun EASY = new SkiRun.Piste(SkiRun.Grade.EASY);

    private final List<Joint> joints = List.of(new Joint("the top", Joint.Kind.TOP),
            new Joint("the meeting", Joint.Kind.MEETING), new Joint("the foot", Joint.Kind.FOOT));
    private final List<Stretch> stretches = List.of(new Stretch("the face", "the top", "the meeting"),
            new Stretch("the long way", "the top", "the meeting"), new Stretch("the run-out", "the meeting",
                    "the foot"));
    private final List<Run> runs = List.of(new Run("the black", "B1", HARD, List.of("the face", "the run-out")),
            new Run("the green", "G1", EASY, List.of("the long way", "the run-out")));
    private final List<Lift> lifts = List.of(new Lift("the chair", "C", Lift.Kind.CHAIR, "the foot", "the top"));
    private final SkiArea hill = new SkiArea("a hill", joints, stretches, runs, lifts);

    @Test
    void aSoundDesignHasNothingWrongWithIt() {
        assertEquals(List.of(), hill.problems());
        assertEquals(List.of("the top", "the meeting", "the foot"), hill.skied().order().orElseThrow().stream()
                .map(Joint::name).toList());
    }

    @Test
    void aStretchTwoRunsShareIsBuiltToTheEasierOfThem() {
        assertEquals(HARD, hill.asked("the face").orElseThrow());
        assertEquals(EASY, hill.asked("the long way").orElseThrow());
        assertEquals(EASY, hill.asked("the run-out").orElseThrow());
        assertEquals(2, hill.along("the run-out").size());
        assertTrue(hill.asked("nowhere").isEmpty());
    }

    @Test
    void aTrackIsEasierThanAnyPiste() {
        final SkiArea tracked = new SkiArea("a hill", joints, stretches, List.of(runs.get(0), runs.get(1),
                new Run("the old road", "", new SkiRun.Track(), List.of("the long way"))), lifts);
        assertEquals(new SkiRun.Track(), tracked.asked("the long way").orElseThrow());
    }

    @Test
    void whatIsWrongIsSaid() {
        final SkiArea broken = new SkiArea("a hill", joints, List.of(stretches.get(0), stretches.get(2),
                new Stretch("the spur", "the meeting", "the top")), List.of(new Run("the black", "B1", HARD,
                        List.of("the face", "the spur", "the run-out")), new Run("the lost", "", EASY,
                        List.of("the gully"))), lifts);
        final List<String> problems = broken.problems();
        assertTrue(problems.contains("the black comes to the top and goes on along the run-out, which leaves"
                + " the meeting"), problems.toString());
        assertTrue(problems.contains("the lost goes along the gully, and there is no such stretch"),
                problems.toString());
        final SkiArea round = new SkiArea("a hill", joints, List.of(stretches.get(0), new Stretch("the spur",
                "the meeting", "the top")), List.of(new Run("the loop", "", EASY, List.of("the face", "the spur"))),
                lifts);
        assertTrue(round.problems().contains("its stretches go round: something is skied down for ever"),
                round.problems().toString());
    }

    @Test
    void aLiftMustSetDownWhereARunLeaves() {
        final SkiArea stranded = new SkiArea("a hill", joints, stretches, runs, List.of(new Lift("the chair", "C",
                Lift.Kind.CHAIR, "the top", "the foot")));
        assertTrue(stranded.problems().contains("the chair sets down at the foot, which no run goes down from"),
                stranded.problems().toString());
    }
}
