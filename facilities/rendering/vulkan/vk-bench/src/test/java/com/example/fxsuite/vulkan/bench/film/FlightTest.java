package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleFunction;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A camera flown: it goes along or by its places, as what has weight does, over the land and with a clear sight. */
class FlightTest {

    private static final double SECONDS = 20;
    private static final double STEP = 0.1;
    private static final double SHAPE = 2.39;

    private final Camera played = new Camera(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0,
            1), 48, 10);

    /** Straight along the world, so many metres a second, fifty up. */
    private Trace straight(final double fast) {
        return trace(at -> new Vec3(0, 5_000, at * fast * 100), at -> 0);
    }

    private Trace trace(final DoubleFunction<Vec3> middle, final DoubleFunction<Integer> yaw) {
        return new Trace(IntStream.rangeClosed(0, (int) (SECONDS / STEP)).mapToObj(at -> new Trace.Moment(middle
                .apply(at * STEP), yaw.apply(at * STEP), played)).toList(), STEP);
    }

    private Ahead ahead(final Carrier by, final Flying how, final Trace trace, final ToDoubleFunction<Vec3> under) {
        final Cuts cuts = new Cuts(List.of(new Cut(0, by, new Lens(36, 2), 0.5, new Vec3(0, 2, 0), how)));
        return new Ahead(cuts.shots(16, SHAPE, under).endingAt(SECONDS), trace, new Lie(under));
    }

    private Flight flown(final Carrier by, final Flying how, final Trace trace, final ToDoubleFunction<Vec3> under) {
        return ahead(by, how, trace, under).flown(0).orElseThrow();
    }

    private Vec3 speed(final Flight flight, final double at) {
        return flight.eye(at + 0.05).minus(flight.eye(at - 0.05)).times(0.1);
    }

    @Test
    void itGoesAlongWithWhatItCanKeepUpWith() {
        final Flight flight = flown(Carrier.DRONE, new Flying().round(90).up(0), straight(15), at -> 0);
        final Vec3 eye = flight.eye(12);
        assertEquals(3_200, eye.x(), 30);
        assertEquals(5_000, eye.y(), 30);
        assertEquals(18_000, eye.z(), 30);
        assertTrue(flight.behind() < 0.5, "behind by " + flight.behind());
    }

    @Test
    void aDroneIsLeftBehindByWhatIsFasterAndAHelicopterIsNot() {
        final Flying how = new Flying();
        final Flight drone = flown(Carrier.DRONE, how, straight(45), at -> 0);
        assertTrue(drone.behind() > 300, "behind by " + drone.behind());
        assertTrue(drone.when() > 19);
        assertTrue(flown(Carrier.HELICOPTER, how, straight(45), at -> 0).behind() < 1);
        assertTrue(flown(Carrier.DRONE, how.real(false), straight(45), at -> 0).behind() < 1);
    }

    @Test
    void itNeverDoesMoreThanSuchAMachineCan() {
        final Trace sharp = trace(at -> new Vec3(at < 8 ? 0 : (at - 8) * 6_000, 5_000 + (at > 12 ? 9_000 : 0), Math.min(
                at, 8) * 6_000), at -> at < 8 ? 0 : 90);
        final Flight flight = flown(Carrier.DRONE, new Flying(), sharp, at -> 0);
        final Weight can = Carrier.DRONE.weight().orElseThrow();
        for (double at = 0.2; at < SECONDS - 0.2; at += 0.1) {
            final Vec3 speed = speed(flight, at);
            assertTrue(Math.hypot(speed.x(), speed.z()) <= can.fastest() * 1.01, "too fast at " + at);
            assertTrue(Math.abs(speed.y()) <= can.climbs() * 1.01, "climbs too fast at " + at);
            final Vec3 pull = speed(flight, at + 0.1).minus(speed(flight, at)).times(10);
            assertTrue(Math.hypot(pull.x(), pull.z()) <= can.pulls() * 1.05, "pulled too hard at " + at);
        }
    }

    @Test
    void theHeavierGoesWiderInATurn() {
        final double round = 0.25;
        final Trace circling = trace(at -> new Vec3(6_000 * Math.sin(round * at), 5_000, 6_000 * Math.cos(round * at)),
                at -> (int) Math.toDegrees(round * at) + 90);
        final double drone = flown(Carrier.DRONE, new Flying(), circling, at -> 0).behind();
        final double helicopter = flown(Carrier.HELICOPTER, new Flying(), circling, at -> 0).behind();
        assertTrue(drone > 0.5 && helicopter > 1.5 * drone, drone + " and " + helicopter);
    }

    @Test
    void itIsUpBeforeAHillAndNeverInIt() {
        final ToDoubleFunction<Vec3> hill = at -> 12_000 * Math.exp(-Math.pow((at.z() - 15_000) / 4_000, 2));
        final Trace over = trace(at -> new Vec3(0, 14_000, at * 1_500), at -> 0);
        final Flight flight = flown(Carrier.DRONE, new Flying().up(-60).round(0), over, hill);
        for (double at = 0; at < SECONDS; at += 0.1) {
            final Vec3 eye = flight.eye(at);
            assertTrue(eye.y() - hill.applyAsDouble(eye) > 140, "in the hill at " + at);
        }
    }

    @Test
    void itClimbsToSeeOverARidge() {
        final ToDoubleFunction<Vec3> ridge = at -> at.x() > 1_200 && at.x() < 1_800 ? 6_500 : 0;
        final Flight flight = flown(Carrier.DRONE, new Flying().round(90).up(0), straight(10), ridge);
        final Vec3 eye = flight.eye(10);
        final double passes = 5_000 + (eye.y() - 5_000) * 1_800 / eye.x();
        assertTrue(passes > 6_500, "it looks past at " + passes);
        assertTrue(flight.raised() > 10, "raised by " + flight.raised());
        assertEquals(0, flown(Carrier.DRONE, new Flying(), straight(10), at -> 0).raised(), 1e-9);
    }

    @Test
    void itIsKeptOverTreesThatStandWhereAPlaceOfItsIs() {
        final Cuts cuts = new Cuts(List.of(new Cut(0, Carrier.DRONE, new Lens(36, 2), 0.5, new Vec3(0, 2, 0), new
                Flying().with(new Waymark(0, new Vec3(50, 4, 0))))));
        final Flight flight = new Ahead(cuts.shots(16, SHAPE, at -> 0).endingAt(SECONDS), straight(1), new Lie(at -> 0,
                at -> at.x() > 3_000 ? 2_500 : 0)).flown(0).orElseThrow();
        assertTrue(flight.eye(10).y() > 2_700, "among the trees, " + flight.eye(10).y() + " up");
    }

    @Test
    void itIsAtItsPlacesAtTheirMoments() {
        final Flying by = new Flying().with(new Waymark(14, new Vec3(90, 30, 100))).with(new Waymark(4, new Vec3(40, 20,
                20))).with(new Waymark(9, new Vec3(40, 35, 70)));
        final Flight flight = flown(Carrier.DRONE, by, straight(15), at -> 1_000);
        assertEquals(0, flight.eye(4).minus(new Vec3(4_000, 3_000, 2_000)).length(), 350);
        assertEquals(0, flight.eye(9).minus(new Vec3(4_000, 4_500, 7_000)).length(), 350);
        assertEquals(0, flight.eye(19).minus(new Vec3(9_000, 4_000, 10_000)).length(), 350);
    }

    @Test
    void whatItIsOfStaysWellInThePictureAndHasRoomAhead() {
        final Trace trace = straight(20);
        final Ahead ahead = ahead(Carrier.HELICOPTER, new Flying().round(90).up(0), trace, at -> 0);
        for (double at = 1; at < SECONDS - 1; at += 0.25) {
            final Camera camera = ahead.flown(0).orElseThrow().camera(at, trace.middle(at));
            final Vec3 to = trace.middle(at).minus(camera.eye());
            final double half = Math.tan(Math.toRadians(camera.fieldOfView()) / 2) * to.dot(camera.ahead());
            final double across = to.dot(camera.right()) / half;
            assertTrue(Math.abs(to.dot(camera.up()) / half) < 0.1);
            // seen from its right it goes to the right: it is kept to the left of the middle
            assertTrue(across < -0.1 && across > -0.5, "it is " + across + " across at " + at);
        }
    }

    @Test
    void itIsKeptOffWhatItIsOf() {
        final Trace still = trace(at -> new Vec3(0, 5_000, 0), at -> 0);
        final Flying through = new Flying().with(new Waymark(2, new Vec3(-60, 50, 0))).with(new Waymark(12, new Vec3(60,
                50, 0)));
        final Flight flight = flown(Carrier.DRONE, through, still, at -> 0);
        for (double at = 0; at < SECONDS; at += 0.1) {
            assertTrue(flight.eye(at).minus(still.middle(at)).length() > 700, "into it at " + at);
        }
    }

    @Test
    void theShotsGoWhereTheFlightDoes() {
        final Trace trace = straight(20);
        final ToDoubleFunction<Vec3> under = at -> 0;
        final Cuts cuts = new Cuts(List.of(new Cut(0, Carrier.PLAYED, new Lens(50, 2), 0.5), new Cut(5, Carrier.DRONE,
                new Lens(50, 2), 0.5)));
        assertTrue(cuts.follow());
        final Shots shots = cuts.shots(16, SHAPE, under).endingAt(SECONDS);
        final Ahead ahead = new Ahead(shots, trace, new Lie(under));
        final Vec3 flown = ahead.flown(1).orElseThrow().eye(9);
        assertEquals(0, shots.seen(9, trace.moment(9), ahead.sight(), under).eye().minus(flown).length(), 1e-6);
        assertEquals(0, shots.seen(9, trace.moment(9), ahead.around(9), under).eye().minus(flown).length(), 1e-6);
        assertEquals(played, shots.seen(3, trace.moment(3), ahead.sight(), under));
    }
}
