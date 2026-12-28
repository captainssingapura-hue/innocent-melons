package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.DoubleJointShaft;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.moving.Moved;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The heavy pickup's front propeller shaft: straight ahead from the transfer case to the axle's gears, as long as those
 * sold for it; clear of all round it wherever the axle goes, with room for the engine to rock; bent little where its
 * joint is single; held in its splines; and far from whirling. The light pickup's transfer case stays the size it was.
 */
@Tag("slow")
class HeavyFrontDriveTest {

    private static final double FINE = 0.25;
    private static final double NONE = 0.05;
    /** As far as the engine and what is bolted to it rocks. */
    private static final double ROCKS = 1.2;
    private static final double INCH = 2.54;

    private final HeavyDriven driven = new HeavyDriven(new RollingFrame(new PickupFrame(FrameSize.HEAVY)));
    private final HeavyFrontDrive front = driven.front();
    private final DoubleJointShaft shaft = front.shaft();

    @Test
    void straightAheadAndAsLongAsThoseSold() {
        assertEquals(shaft.from().at().x(), shaft.to().at().x(), 1e-6);
        assertTrue(shaft.length() > 36 * INCH && shaft.length() < 39.5 * INCH, "long " + shaft.length());
    }

    /** The chain's 98 links of 0.4346 inch go round two wheels of 40 teeth so far apart. */
    @Test
    void itsTransferCaseAsWideAsItsChainIsLong() {
        final double chain = (98 - 40) / 2.0 * 0.4346 * INCH;
        assertEquals(chain, new DriveSize(FrameSize.HEAVY).transfer().apart(), 0.1);
        assertEquals(25.7, new DriveSize(FrameSize.LIGHT).transfer().apart(), 0.1);
    }

    @ParameterizedTest
    @CsvSource({"0,0", "10,10", "-10,-10", "8,-8", "-8,8"})
    void clearOfAllRoundItWhereverTheAxleIs(final double left, final double right) {
        final Map<String, Mesh> round = round(left, right);
        final Mesh is = shaft.mesh(front.axle(left, right));
        assertEquals(List.of(), Stream.of(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(-1, 0, 0),
                new Vec3(0, 1, 0), new Vec3(0, -1, 0)).flatMap(way -> met(is, way.times(ROCKS), round)).toList());
    }

    /** At 160 km/h, more than such a truck is let go, on tyres 79.9 cm high, its axle geared 3.73 to 1. */
    @Test
    void bentLittleAtTheAxleAndHeldInItsSplines() {
        for (int left = -10; left <= 10; left += 2) {
            for (int right = -10; right <= 10; right += 2) {
                final Flange now = front.axle(left, right);
                final String at = " at " + left + ", " + right;
                assertTrue(shaft.bent(now)[0] < 18, "its double joint bent " + shaft.bent(now)[0] + at);
                assertTrue(shaft.bent(now)[1] < 5, "its single one bent " + shaft.bent(now)[1] + at);
                assertTrue(shaft.held(now) > 8, "held by " + shaft.held(now) + at);
                assertTrue(-shaft.slid(now) < shaft.room() - 1, "together by " + -shaft.slid(now) + at);
            }
        }
        assertTrue(shaft.whirls() > 1.15 * 160 / 3.6 / (Math.PI * 0.799) * 60 * 3.73);
    }

    /** What it is bolted to at either end left out, as it is one with them. */
    private Stream<String> met(final Mesh is, final Vec3 by, final Map<String, Mesh> round) {
        final Mesh now = moved(is, new Moved(p -> p.plus(by)));
        return round.entrySet().parallelStream().filter(e -> new Shared(now, e.getValue(), FINE).volume() > NONE)
                .map(e -> e.getKey() + " " + by);
    }

    private Map<String, Mesh> round(final double left, final double right) {
        final Map<String, Mesh> all = new TreeMap<>();
        driven.assembled().placed().forEach((p, at) -> all.put(p.said(), moved(p.shape().form(),
                new Moved(q -> q.plus(at)))));
        driven.rolling().frontPosed(left, right).parts().forEach((name, now) -> all.put(name,
                moved(now.form().orElseGet(() -> all.get(name)), now.moved())));
        all.keySet().removeAll(List.of(HeavyFrontDrive.SHAFT, "transfer case", "front pinion"));
        return all;
    }

    private Mesh moved(final Mesh mesh, final Moved by) {
        return new Mesh(mesh.points().stream().map(by::of).toList(), mesh.facings().stream().map(by::turned).toList(),
                mesh.corners());
    }
}
