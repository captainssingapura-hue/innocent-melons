package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.FrontDifferential;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.rear.Flange;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.RearKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What drives the light pickup in its frame, with either rear axle: every part reached and meeting where it is joined;
 * nothing where something else is but what is fitted into it; and the shaft to the rear axle clear of all it runs over
 * and under as the axle goes up and down, held in its splines, bent alike at both its joints and far from whirling.
 */
class DrivenFrameTest {

    private static final double FINE = 0.25;
    /** What is fitted into what, each way round by name, and how much of the same room they may take up. */
    private static final Map<String, Double> FITTED = Map.of();

    private RollingFrame rolling(final RearKind kind) {
        return new RollingFrame(new PickupFrame(kind));
    }

    private Map<String, Mesh> placed(final Assembled made, final boolean drives) {
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            if (drives(p) == drives) {
                all.put(p.said(), new Merged(List.of(new Merged.Placed(p.shape().form(), new Mat4(at)))).mesh());
            }
        });
        return all;
    }

    private boolean drives(final PartAt p) {
        final Group group = p.part().group();
        return group == Group.ENGINE || group == Group.EXHAUST || group == Group.COOLING || group == Group.COVERS
                || Stream.of("gearbox", "torque converter", "gearbox mount", "transfer case",
                RearDrive.SHAFT, FrontDrive.SHAFT, FrontDrive.HALF, FrontDifferential.NAME, FuelTank.NAME,
                FuelTank.STRAPS)
                .anyMatch(p.part().name()::equals);
    }

    @ParameterizedTest
    @EnumSource(RearKind.class)
    void everyPartReachedAndMeetingWhereItIsJoined(final RearKind kind) {
        assertEquals(List.of(), new DrivenFrame(rolling(kind)).assembled().problems(1e-6));
    }

    @ParameterizedTest
    @EnumSource(RearKind.class)
    void nothingWhereSomethingElseIs(final RearKind kind) {
        final Assembled made = new DrivenFrame(rolling(kind)).assembled();
        final Map<String, Mesh> drives = placed(made, true);
        final Map<String, Mesh> rest = placed(made, false);
        final List<String> own = drives.keySet().stream().filter(n -> !n.startsWith("V6") || n.contains("block")
                || n.contains("crankshaft") || n.contains("oil pan")).toList();
        final List<String> met = Stream.concat(drives.keySet().parallelStream().flatMap(a -> rest.keySet().stream()
                .map(b -> met(a, drives.get(a), b, rest.get(b)))), own.parallelStream().flatMap(a -> drives.keySet()
                .stream().filter(b -> (a.compareTo(b) < 0 || b.startsWith("V6") && !a.startsWith("V6"))
                && !(a.startsWith("V6") && b.startsWith("V6") && !b.contains("oil pan")))
                .map(b -> met(a, drives.get(a), b, drives.get(b)))))
                .filter(s -> !s.isEmpty()).sorted().toList();
        assertEquals(List.of(), met);
    }

    @ParameterizedTest
    @CsvSource({"-10", "-5", "5", "10"})
    void itsShaftClearAsTheAxleGoesUpAndDown(final double up) {
        final RollingFrame rolling = rolling(RearKind.LEAF);
        final DrivenFrame driven = new DrivenFrame(rolling);
        final Mesh shaft = driven.drive().shaft().mesh(rolling.rear().flange(up));
        final Assembled made = driven.assembled();
        final Map<String, Mesh> rest = placed(made, false);
        rest.putAll(placed(made, true));
        rest.remove(RearDrive.SHAFT);
        rest.remove("rear axle");
        assertEquals(List.of(), rest.entrySet().parallelStream().map(e -> met(RearDrive.SHAFT, shaft, e.getKey(),
                e.getValue())).filter(s -> !s.isEmpty()).sorted().toList());
    }

    @ParameterizedTest
    @EnumSource(RearKind.class)
    void itsShaftHeldInItsSplinesAndBentAlikeAtBothJoints(final RearKind kind) {
        final RollingFrame rolling = rolling(kind);
        final PropellerShaft shaft = new DrivenFrame(rolling).drive().shaft();
        for (int up = -10; up <= 10; up++) {
            final Flange now = rolling.rear().flange(up);
            final double[] bent = shaft.bent(now);
            assertTrue(Math.abs(shaft.slid(now)) < 3, "in its splines: " + shaft.slid(now));
            assertEquals(bent[0], bent[1], 1.6, "bent alike at " + up);
            assertTrue(bent[0] < 13, "bent no more than a joint may be, going fast: " + bent[0]);
        }
    }

    /** At 180 km/h in its highest gear, or any other: its wheels 87.3 cm across, its axle geared 4.1 to 1. */
    @ParameterizedTest
    @EnumSource(RearKind.class)
    void itsShaftFarFromWhirling(final RearKind kind) {
        final double turns = 50 / (Math.PI * 0.873) * 60 * 4.1;
        assertTrue(new DrivenFrame(rolling(kind)).drive().shaft().whirls() > 1.15 * turns);
    }

    private String met(final String a, final Mesh one, final String b, final Mesh other) {
        final double both = new Shared(one, other, FINE).volume();
        final double fitted = Math.max(FITTED.getOrDefault(a + " in " + b, 0.0), FITTED.getOrDefault(b + " in " + a,
                0.0));
        return both <= Math.max(0.05, fitted) ? "" : a + " in " + b + ": " + Math.round(both * 10) / 10.0;
    }
}
