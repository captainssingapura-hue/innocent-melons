package melons.innocent.lifts.linings;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Jointed;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Lining;
import melons.innocent.lifts.spec.Linings;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Each lining on lifts of several sizes. */
class LinedTest {

    private static final double WALL = 15;

    private final List<Shaft> shafts = List.of(new Shaft(280, 230), new Shaft(172.5, 210), new Shaft(320, 320),
            new Shaft(150, 140));

    private Lift lift(final Shaft shaft, final Lining lining) {
        return new Deriving(new Bank(shaft, IntStream.range(0, 4).mapToObj(at -> new Landing(String.valueOf(at + 1),
                20 + at * 320)).toList(), 1, new Stated(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(lining)))).lifts().getFirst().lift();
    }

    private boolean solidsCovered(final Umbrella whole, final List<Facing> all) {
        return whole.parts(whole.bounds()).stream().map(whole::part).allMatch(part ->
                part.umbrella() instanceof Jointed ? solidsCovered(part.umbrella(), all)
                        : all.stream().anyMatch(facing -> facing.box().equals(part.umbrella().bounds())));
    }

    @Test
    void everyPartOfTheLiftIsDrawnWhereItIsBuilt() {
        for (final Shaft shaft : shafts) {
            for (final Lining lining : new Linings().all()) {
                final Lift lift = lift(shaft, lining);
                assertTrue(solidsCovered(new PassengerLift(lift).made(), new Lined(lift, WALL).facings()),
                        lining.name());
            }
        }
    }

    @Test
    void whatIsPutUpInACarStaysWithinItsWallsAndANarrowWayFromThem() {
        for (final Shaft shaft : shafts) {
            for (final Lining lining : new Linings().all()) {
                final Lift lift = lift(shaft, lining);
                final double a = lift.car().wide() / 2 - 4;
                final double back = -lift.shaft().deep() / 2 + 14;
                final double front = back + lift.car().deep() - 8;
                final Bounds room = new Bounds(new Spot(-a, 0, back), new Spot(a, lift.car().high(), front));
                final Bounds free = new Bounds(new Spot(-a + 7.3, 0, back + 7.3), new Spot(a - 7.3,
                        lift.car().high() - 0.9, front));
                final List<Facing> up = new Room(room, lining).facings(List.of("car"));
                assertTrue(up.size() > 6, lining.name());
                for (final Facing facing : up) {
                    final Bounds box = facing.box();
                    assertEquals(room, room.and(box), lining.name() + " " + facing);
                    assertTrue(!free.overlaps(box), lining.name() + " " + facing);
                }
            }
        }
    }

    @Test
    void aPieceIsDrawnJustWhereItsBoxIsAndFacesOutward() {
        final Lift lift = lift(shafts.getFirst(), new Linings().luxury());
        for (final Facing facing : new Lined(lift, WALL).facings()) {
            final Clad.Piece piece = new Clad(List.of(facing)).pieces().getFirst();
            final Spot middle = facing.box().middle();
            final List<Vec3> points = piece.mesh().points();
            assertEquals(facing.box().least().across(), points.stream().mapToDouble(Vec3::x).min().orElseThrow(), 1e-9);
            assertEquals(facing.box().most().up(), points.stream().mapToDouble(Vec3::y).max().orElseThrow(), 1e-9);
            assertEquals(facing.box().least().along(), points.stream().mapToDouble(Vec3::z).min().orElseThrow(), 1e-9);
            for (int at = 0; at < points.size(); at++) {
                final Vec3 out = points.get(at).minus(new Vec3(middle.across(), middle.up(), middle.along()));
                assertTrue(out.dot(piece.mesh().facings().get(at)) > 0, facing + "");
            }
            final List<Integer> corners = piece.mesh().corners();
            final Vec3 first = points.get(corners.get(0));
            assertTrue(points.get(corners.get(1)).minus(first).cross(points.get(corners.get(2)).minus(first))
                    .dot(piece.mesh().facings().get(corners.get(0))) > 0, "wound the other way: " + facing);
        }
    }

    @Test
    void aWholeLiftIsFewPieces() {
        for (final Lining lining : new Linings().all()) {
            final List<Clad.Piece> pieces = new Clad(new Lined(lift(shafts.getFirst(), lining), WALL).facings())
                    .pieces();
            // two leaves to each landing and the car, and a few of each finish for what stays and for the car
            assertTrue(pieces.size() <= 10 + 12, lining.name() + " " + pieces.size());
        }
    }
}
