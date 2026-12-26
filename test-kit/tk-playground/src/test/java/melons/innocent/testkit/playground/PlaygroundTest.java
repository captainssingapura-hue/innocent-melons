package melons.innocent.testkit.playground;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every lane of the playground walked along with no window, by each engine, at three sizes, at a run and at a walk,
 * and how each came out said beside how it should. What today's walk gets wrong at full size is held as it is, so
 * that a change to it is seen; it is a list of faults, not of what is wanted, and an engine that is right has none.
 */
@Tag("slow")
class PlaygroundTest {

    private final Playground playground = new Playground();

    /** The lanes that do not come out as they should, of those that are settled, and any it hangs in, each with how. */
    private List<String> wrong(final int engine, final double size, final boolean running) {
        final List<String> wrong = new ArrayList<>();
        for (final Lane lane : playground.lanes()) {
            final Outcome should = lane.expected(engine == Trying.FOUR ? Who.FOUR_LEGS : Who.TWO_LEGS, size);
            final Outcome came = new Trying(playground, engine, size, running).along(lane);
            if (came != should && (should != Outcome.OPEN || came == Outcome.HUNG)) {
                wrong.add(lane.name() + ": " + came.words() + ", not " + should.words());
            }
        }
        System.out.println(String.format(Locale.ENGLISH, "PLAYGROUND %s, at %.0f%% of full size, at a %s: %d of %d"
                + " lanes wrong: %s", playground.engines().names().get(engine), size * 100, running ? "run" : "walk",
                wrong.size(), playground.lanes().size(), wrong));
        return wrong;
    }

    @Test
    void whatTheTownsWalkGetsWrongAtFullSizeIsAsItWas() {
        final List<String> known = List.of("1 slope up 40 degrees: left hanging, not walked over",
                "1 slope down 40 degrees: fallen from, not walked over",
                "6 stair up, steep: fallen from, not walked over",
                "6 stair down, ordinary: fallen from, not walked over",
                "6 stair down, steep: fallen from, not walked over",
                "6 stair down, uneven: fallen from, not walked over",
                "8 gap 10 cm: fallen from, not walked over",
                "8 gap 30 cm: fallen from, not walked over",
                "11 kerb then gap: fallen from, not walked over",
                "11 gap then kerb: fallen from, not walked over",
                "17 roof to roof, level: fallen from, not walked over",
                "17 roof to roof, 20 cm higher: fallen from, not walked over",
                "17 roof to roof, 20 cm lower: fallen from, not walked over",
                "20 plank 20 cm wide: walked over, not stopped at",
                "7 parapet 60 cm: stopped at, not climbed over",
                "7 parapet 110 cm: stopped at, not climbed over",
                "7 parapet 160 cm: stopped at, not climbed over",
                "7 parapet 110 cm at a roof's edge: stopped at, not climbed over",
                "7 into a parapet sloping 8%: stopped at, not climbed over",
                "7 up along the top of a parapet sloping 8%: walked over, not stopped at",
                "7 down along the top of a parapet sloping 8%: walked over, not stopped at",
                "7 into a parapet sloping 20%: stopped at, not climbed over",
                "7 up along the top of a parapet sloping 20%: walked over, not stopped at",
                "7 down along the top of a parapet sloping 20%: walked over, not stopped at",
                "7 into a parapet sloping 40%: stopped at, not climbed over",
                "7 up along the top of a parapet sloping 40%: walked over, not stopped at",
                "7 down along the top of a parapet sloping 40%: walked over, not stopped at",
                "21 off the spiral over a plank 20 cm wide, 9 m long: walked over, not stopped at",
                "21 back to the spiral over a plank 20 cm wide, 9 m long: walked over, not stopped at",
                "22 twin planks 20 cm wide, 10 cm apart: fallen from, not walked over",
                "22 twin planks 20 cm wide, 20 cm apart: left hanging, not walked over",
                "22 twin planks 20 cm wide, 34 cm apart: left hanging, not walked over",
                "22 twin planks 20 cm wide, 50 cm apart: left hanging, not stopped at",
                "22 twin planks 14 cm wide, 20 cm apart: left hanging, not walked over",
                "22 twin planks 20 cm wide, 20 cm apart, one 15 cm higher: left hanging, not walked over");
        assertEquals(known, wrong(0, 1, true));
        // at a walk two it falls from at a run it is left hanging in, and it does not get up the spiral's parapet
        final List<String> walked = new ArrayList<>(known.stream().map(said -> said.startsWith("6 stair up, steep")
                || said.startsWith("11 gap then kerb") ? said.replace("fallen from", "left hanging") : said).toList());
        walked.add(27, "21 into the spiral's parapet: stopped at, not climbed over");
        assertEquals(walked, wrong(0, 1, false));
    }

    @Test
    void theSurfaceMovesGetNoLaneWrongAtAnySize() {
        final List<String> wrong = new ArrayList<>();
        for (final double size : new double[] {1, 0.8, 0.6, 0.4}) {
            wrong.addAll(wrong(1, size, true));
            wrong.addAll(wrong(1, size, false));
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void theRobotOnFourLegsComesOutAsItsOwnMeasuresHaveIt() {
        final List<String> wrong = new ArrayList<>();
        for (final double size : new double[] {1, 0.7}) {
            wrong.addAll(wrong(Trying.FOUR, size, true));
            wrong.addAll(wrong(Trying.FOUR, size, false));
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void everyOtherSizeAndEngineIsTriedAndSaid() {
        for (final double size : new double[] {0.6, 0.4}) {
            wrong(0, size, true);
            wrong(0, size, false);
        }
        for (final double size : new double[] {1, 0.6, 0.4}) {
            wrong(2, size, true);
            wrong(2, size, false);
        }
    }

    @Test
    void everyPieceAndEveryLaneHasANameOfItsOwn() {
        final List<String> pieces = playground.pieces().stream().map(Piece::name).toList();
        assertEquals(pieces.size(), new HashSet<>(pieces).size());
        final List<String> lanes = playground.lanes().stream().map(Lane::name).toList();
        assertEquals(lanes.size(), new HashSet<>(lanes).size());
    }
}
