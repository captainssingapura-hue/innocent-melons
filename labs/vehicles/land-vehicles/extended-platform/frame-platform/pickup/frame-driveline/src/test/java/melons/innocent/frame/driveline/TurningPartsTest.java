package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.parts.moving.Turns;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What turns in either pickup, and which way: the crank's top to the vehicle's left, and the propeller shafts' with it,
 * as an engine seen from ahead turns clockwise; what the belts' backs are on, the other way; and through the gears in a
 * live axle, its wheels' tops ahead.
 */
class TurningPartsTest {

    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final DrivenPickup.Wheels LEVEL = new DrivenPickup.Wheels(0, 0);
    private static final double BIT = 0.01;
    private static final double SLICE = 4;

    private Chassis chassis(final FrameSize size) {
        return new Chassis(new PickupFrame(size), new Offered(size).engines().getLast(), SprungOn.LEAVES);
    }

    /** How a part goes round as its shaft makes one turn: along its axis as a right-handed screw goes, so many. */
    private Vec3 round(final Spinning part) {
        return part.about().way().unit().times(part.per());
    }

    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void eachOnceAndAPartOfIt(final FrameSize size) {
        final Chassis.Made made = chassis(size).made();
        final Set<String> parts = made.assembled().placed().keySet().stream().map(p -> p.said())
                .collect(Collectors.toSet());
        final List<Spinning> all = new TurningParts(made.chassis().driven()).spinning();
        final Set<String> named = new HashSet<>();
        for (final Spinning each : all) {
            assertTrue(parts.contains(each.part()), each.part() + " is a part of it");
            assertTrue(named.add(each.part()), each.part() + " once");
        }
        final Set<String> round = parts.stream().filter(p -> p.endsWith("pulley") || p.endsWith("fan")
                || p.endsWith("fan clutch") || p.endsWith("crown wheel") || p.endsWith("pinion")
                || p.endsWith("hub lock")).collect(Collectors.toSet());
        assertTrue(named.containsAll(round), "all that is round turns: " + round);
        assertTrue(parts.containsAll(new TurningParts(made.chassis().driven()).shafts(LEVEL, LEVEL, new Turns())
                .parts().keySet()));
    }

    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void theBeltsPulleysAsTheCrankButWhereItsBackIsOnThem(final FrameSize size) {
        for (final Spinning each : chassis(size).driven().ahead()) {
            if (each.shaft().equals(TurningParts.CRANK)) {
                final boolean backed = each.part().contains("idler") || each.part().contains("tensioner");
                assertTrue(round(each).dot(AHEAD) * (backed ? -1 : 1) > 0.4, each.part());
            }
        }
    }

    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void itsWheelsRollAheadAndItsPropellerShaftsGoAsTheCrankDoes(final FrameSize size) {
        final TurningParts turning = new TurningParts(chassis(size).driven());
        turning.spinning().stream().filter(s -> s.part().endsWith(" wheel") && s.shaft().endsWith(" wheel"))
                .forEach(s -> assertEquals(1, round(s).dot(RIGHT), 1e-9, s.part()));
        final Posture still = turning.shafts(LEVEL, LEVEL, new Turns());
        final Posture now = turning.shafts(LEVEL, LEVEL, new Turns(Map.of(RearDrive.SHAFT, BIT, FrontDrive.SHAFT,
                BIT)));
        for (final String shaft : List.of(RearDrive.SHAFT, FrontDrive.SHAFT)) {
            assertTrue(swept(still.parts().get(shaft).form().orElseThrow(),
                    now.parts().get(shaft).form().orElseThrow()) > 0, shaft);
        }
    }

    /** What a form's points sweep going to where they are now: more than nought, their tops go to the left. */
    private double swept(final Mesh was, final Mesh now) {
        final Map<Long, List<Integer>> slices = new TreeMap<>();
        for (int k = 0; k < was.points().size(); k++) {
            slices.computeIfAbsent(Math.round(was.points().get(k).z() / SLICE), z -> new ArrayList<>()).add(k);
        }
        double swept = 0;
        for (final List<Integer> slice : slices.values()) {
            final Vec3 middle = slice.stream().map(was.points()::get).reduce(Vec3::plus).orElseThrow()
                    .times(1.0 / slice.size());
            for (final int k : slice) {
                final Vec3 off = was.points().get(k).minus(middle);
                final Vec3 went = now.points().get(k).minus(was.points().get(k));
                swept += off.x() * went.y() - off.y() * went.x();
            }
        }
        return swept;
    }

    /** Each pinion as its propeller shaft, and its crown wheel the wheels' way, slower by its teeth. */
    @Test
    void theGearsInItsLiveAxlesGoTogether() {
        final List<Spinning> all = new TurningParts(chassis(FrameSize.HEAVY).driven()).spinning();
        for (final String axle : List.of("front ", "rear ")) {
            final Spinning pinion = named(all, axle + "pinion");
            final Spinning crown = named(all, axle + "crown wheel");
            assertTrue(round(pinion).dot(AHEAD) > 0.9, "as its propeller shaft does");
            assertEquals(11.0 / 41, round(crown).dot(RIGHT), 1e-9, "and the wheels ahead");
        }
        for (final String part : List.of("right rear axle shaft", "left rear axle shaft", "right front hub lock")) {
            assertEquals(1, round(named(all, part)).dot(RIGHT), 1e-9, part);
        }
    }

    private Spinning named(final List<Spinning> all, final String part) {
        return all.stream().filter(s -> s.part().equals(part)).findFirst().orElseThrow();
    }

    /** A shaft in the front axle's tube turned a quarter: what was its top is ahead, on its own side alone. */
    @Test
    void theShaftsInItsFrontAxleWithTheirOwnWheels() {
        final TurningParts turning = new TurningParts(chassis(FrameSize.HEAVY).driven());
        final Posture now = turning.shafts(LEVEL, LEVEL, new Turns(Map.of("right front" + TurningParts.INNER, 0.25)));
        final double high = 39.965;
        for (final String part : List.of("long front axle shaft", "right front axle joint", "right front stub shaft")) {
            final Vec3 top = now.parts().get(part).moved().of(new Vec3(40, high + 10, 0));
            assertTrue(top.z() > 8, part + ": " + top);
        }
        final Vec3 still = now.parts().get("short front axle shaft").moved().of(new Vec3(-40, high + 10, 0));
        assertEquals(high + 10, still.y(), 1e-6, "the left one stands");
    }
}
