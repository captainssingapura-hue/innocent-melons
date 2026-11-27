package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a shape answers of itself, whatever shape it is. Whether a spot is within it: how far in by the shortest
 * way out, and which way that is; nothing, at its outside and beyond. And its surface under a spot: a box's top
 * face, level, as far from its nearest edge as the spot is; a round thing's own outside; nothing beside either. A
 * slab answers as the box it is. Every shape answers both, so nothing that asks need know which shape it asks.
 */
class WithinTest {

    private final Spot down = new Spot(0, -1, 0);

    @Test
    void aSpotWithinABoxIsSoFarInByTheShortestWayOut() {
        final Box box = new Box(40, 20, 60);
        final Within near = box.within(new Spot(15, 2, 0)).orElseThrow();
        assertEquals(5, near.deep(), 1e-12, "five from its right face, eight from its top");
        assertEquals(new Spot(1, 0, 0), near.out());
        assertEquals(-1, box.within(new Spot(0, -9, 0)).orElseThrow().out().up(), 0, "out through its floor");
        assertTrue(box.within(new Spot(20, 0, 0)).isEmpty(), "at its face it is not within");
        assertTrue(box.within(new Spot(0, 11, 0)).isEmpty());
        assertEquals(box.within(new Spot(15, 2, 0)), new Slab(box).within(new Spot(15, 2, 0)), "a slab as its box");
    }

    @Test
    void aSpotWithinARoundThingIsPushedOutTheWayItFacesThere() {
        final Ellipsoid ball = new Ellipsoid(200);
        final Within in = ball.within(new Spot(0, 90, 0)).orElseThrow();
        assertEquals(10, in.deep(), 1e-9);
        assertEquals(new Spot(0, 1, 0), in.out());
        assertTrue(ball.within(new Spot(0, 100, 0)).isEmpty());
        assertTrue(ball.within(new Spot(80, 80, 0)).isEmpty(), "outside it, though inside the box round it");
        final Within egg = new Ellipsoid(200, 100, 200).within(new Spot(0, 40, 0)).orElseThrow();
        assertEquals(10, egg.deep(), 1e-9, "an egg half as high is half as far through");
    }

    @Test
    void everyShapeSaysItsOwnSurfaceUnderASpot() {
        final Topped top = new Box(40, 20, 60).under(new Spot(12, 50, 0), down, 100).orElseThrow();
        assertEquals(new Spot(12, 10, 0), top.at());
        assertEquals(new Spot(0, 1, 0), top.faces());
        assertEquals(8, top.within(), 1e-12, "eight from its nearest edge");
        assertEquals(40, top.below(), 1e-12);
        assertTrue(new Box(40, 20, 60).under(new Spot(25, 50, 0), down, 100).isEmpty(), "beside it");
        final Topped round = new Ellipsoid(200).under(new Spot(60, 150, 0), down, 100).orElseThrow();
        assertEquals(80, round.at().up(), 1e-9, "on the ball");
        assertEquals(0, round.faces().minus(new Spot(0.6, 0.8, 0)).length(), 1e-12, "facing as the ball does");
        assertTrue(new Ellipsoid(200).under(new Spot(60, 150, 0), down, 50).isEmpty(), "further under than reached");
    }
}
