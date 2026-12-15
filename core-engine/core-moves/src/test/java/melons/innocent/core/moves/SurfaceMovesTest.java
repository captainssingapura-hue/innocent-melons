package melons.innocent.core.moves;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Fell;
import melons.innocent.core.subworld.Level;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Strip;
import melons.innocent.core.subworld.Topside;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The surface ahead read from things side by side, each a provider of its own, the moves it offers, and a figure of
 * full size carried over it, with nothing else round it.
 */
class SurfaceMovesTest {

    private static final double TICK = 1.0 / 120;
    private final Limits limits = new Limits(64, 188);
    private final Spot ahead = new Spot(0, 0, 1);

    /** Boxes 3 m wide one after another along, each from where, to where and how high, with the ground or without. */
    private Surroundings boxes(final boolean ground, final double[]... boxes) {
        final List<Walkable> surfaces = new ArrayList<>();
        final List<Solid> solids = new ArrayList<>();
        for (final double[] box : boxes) {
            final Pieces pieces = new Pieces(List.of(new Bounds(new Spot(-150, 0, box[0]),
                    new Spot(150, box[2], box[1]))));
            surfaces.add(new Topside("box " + surfaces.size(), new SubWorlds.GenericBuilding(), pieces, 1));
            solids.add(new Solid(pieces, Optional.empty()));
        }
        if (ground) {
            surfaces.add(new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1));
        }
        return new Surroundings(surfaces, solids);
    }

    private Section read(final Surroundings around, final double high) {
        final Spot feet = new Spot(0, high, 0);
        return new Reading(around, limits).read(feet, around.top(feet, high, 1).orElseThrow(), ahead, 300);
    }

    private List<String> moves(final Surroundings around, final double high) {
        return new Available(limits).of(read(around, high)).stream().map(Move::name).toList();
    }

    @Test
    void twoTopsThatMeetAreOneCurveWhoeverProvidesThem() {
        final Section section = read(boxes(false, new double[] {-100, 120, 300}, new double[] {120, 900, 300}), 300);
        assertEquals(1, section.stretches().size(), section.said(section.start()));
        assertInstanceOf(Stretch.Curve.class, section.stretches().getFirst());
    }

    @Test
    void aGapIsFoundToAFractionOfACentimetreAndStridedAcross() {
        final Surroundings around = boxes(false, new double[] {-100, 120, 300}, new double[] {150, 900, 300});
        final Stretch.Gap gap = assertInstanceOf(Stretch.Gap.class, read(around, 300).stretches().get(1));
        assertEquals(120, gap.from(), 0.3);
        assertEquals(150, gap.to(), 0.3);
        assertEquals(List.of("follow", "stride across", "follow"), moves(around, 300));
    }

    @Test
    void aRoofALittleHigherIsStridedOntoAMuchHigherOneClimbedAndOneTooHighNeither() {
        assertEquals(List.of("follow", "stride across", "follow"),
                moves(boxes(false, new double[] {-100, 120, 600}, new double[] {150, 900, 620}), 600));
        assertEquals(List.of("follow", "climb", "follow"),
                moves(boxes(false, new double[] {-100, 120, 600}, new double[] {150, 900, 720}), 600));
        assertEquals(List.of("follow"),
                moves(boxes(false, new double[] {-100, 120, 600}, new double[] {150, 900, 900}), 600));
    }

    @Test
    void lowerThanAStepOrWiderThanItselfIsLeftToFreeFall() {
        assertEquals(List.of("follow", "leave"), moves(boxes(true, new double[] {-100, 120, 45}), 45));
        assertEquals(List.of("follow", "leave"),
                moves(boxes(false, new double[] {-100, 120, 300}, new double[] {220, 900, 300}), 300));
    }

    @Test
    void aKerbWithAGapJustPastItIsSeenWholeBeforeEither() {
        assertEquals(List.of("follow", "step up", "follow", "stride across", "follow"), moves(boxes(false,
                new double[] {-100, 100, 300}, new double[] {100, 140, 315}, new double[] {170, 900, 315}), 300));
    }

    @Test
    void aThinWallIsClimbedOnto() {
        final Surroundings around = boxes(true, new double[] {100, 120, 110});
        assertEquals(List.of("follow", "climb", "follow", "leave"), moves(around, 0));
    }

    @Test
    void whatBearsASlopeNeverBarsASmallFigureGoingUpIt() {
        final Walkable slope = new Strip("the slope", new SubWorlds.GenericRoad(), new Spot(0, 0, 0),
                new Spot(0, 80, 1_000), 150, 0, 1);
        final List<Bounds> flat = new ArrayList<>();
        for (int piece = 0; piece < 5; piece++) {
            flat.add(new Bounds(new Spot(-150, 16 * piece - 20, 200 * piece), new Spot(150, 16 * (piece + 1),
                    200 * (piece + 1))));
        }
        final Surroundings around = new Surroundings(List.of(slope), List.of(new Solid(new Pieces(flat),
                Optional.of(slope))));
        final SurfaceMoves moves = new SurfaceMoves(new Limits(64 * 0.4, 188 * 0.4), new Automatic());
        final Spot feet = new Spot(0, 2, 25);
        Going now = new Going(feet, new Spot(0, 0, 0), around.top(feet, 3, 3).orElseThrow());
        for (int tick = 0; tick < 240; tick++) {
            now = moves.stepped(now, new Spot(0, 0, 300), around, TICK).now().orElseThrow();
            assertEquals(now.on().high(), now.feet().up(), 1, "its feet on the slope");
        }
        assertTrue(now.feet().along() > 550, "gone two seconds up it: " + now.feet());
    }

    @Test
    void itGoesAcrossAGapWithNoChangeOfPaceAndOffTheEndGoingAsItWas() {
        final Surroundings around = boxes(false, new double[] {-100, 120, 300}, new double[] {150, 400, 300});
        final SurfaceMoves moves = new SurfaceMoves(limits, new Automatic());
        final Spot feet = new Spot(0, 300, 0);
        Going now = new Going(feet, new Spot(0, 0, 760), around.top(feet, 300, 1).orElseThrow());
        boolean strode = false;
        Optional<Fell> left = Optional.empty();
        double last = 0;
        while (left.isEmpty()) {
            final SurfaceMoves.Came came = moves.stepped(now, new Spot(0, 0, 760), around, TICK);
            left = came.left();
            if (came.now().isPresent()) {
                now = came.now().get();
                strode = strode || now.under().isPresent();
                assertEquals(300, now.feet().up(), 1e-6);
                assertTrue(now.feet().along() - last < 13, "never at a jump");
                last = now.feet().along();
            }
        }
        assertTrue(strode, "it strode across the gap");
        assertEquals(760, left.get().going().along(), 1e-6, "off the end going as it was");
        assertTrue(left.get().feet().along() > 400, "past the end: " + left.get().feet());
    }

    @Test
    void askedAlongAWallAtASlantItGoesPastAndDoesNotClimb() {
        final Surroundings around = boxes(true, new double[] {100, 120, 110});
        final SurfaceMoves moves = new SurfaceMoves(limits, new Automatic());
        final Spot feet = new Spot(-100, 0, 0);
        Going now = new Going(feet, new Spot(0, 0, 0), around.top(feet, 0, 1).orElseThrow());
        for (int tick = 0; tick < 100; tick++) {
            now = moves.stepped(now, new Spot(300, 0, 170), around, TICK).now().orElseThrow();
            assertFalse(now.under().isPresent(), "nothing but going along");
        }
        assertTrue(now.feet().across() > 50, "gone along the wall: " + now.feet());
    }

    @Test
    void aBodyComeDownOnBothSidesOfAGapItFitsGoesOnDown() {
        final Surroundings around = boxes(true, new double[] {-400, 0, 300}, new double[] {75, 400, 300});
        final Falling falling = new Falling(limits, 981);
        Optional<Fell> fell = Optional.of(new Fell(new Spot(0, 300, 5), new Spot(0, 0, 180)));
        Optional<Going> down = Optional.empty();
        for (int tick = 0; tick < 600 && down.isEmpty(); tick++) {
            final SurfaceMoves.Came came = falling.stepped(fell.orElseThrow(), around, TICK);
            fell = came.left();
            down = came.now();
        }
        assertEquals("the ground", down.orElseThrow().on().on().provider());
    }
}
