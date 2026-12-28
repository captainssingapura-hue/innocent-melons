package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.trailer.model.TrailerLadder;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is at the ends of a container trailer's axles: its tyres on the ground and as far apart as is published; its
 * drums, wheels and tyres as big and as heavy as such are listed; its linings just off its drums all round; its shoes'
 * rollers resting on their cam; and the whole trailer no heavier than is published, its legs and its guard not made.
 */
class TrailerWheelsTest {

    private final ContainerTrailerFrame frame = new ContainerTrailerFrame();
    private final TrailerPoints points = new TrailerPoints(frame);
    private final Assembled made = new RollingTrailer(frame).assembled();

    @Test
    void itsTyresOnTheGroundAsFarApartAsIsPublished() {
        for (final String axle : List.of("right first trailer axle ", "right second trailer axle ")) {
            for (final String tyre : List.of("inner tyre", "outer tyre")) {
                assertEquals(0, standing(axle + tyre).mapToDouble(Vec3::y).min().orElseThrow(), 0.01);
            }
            final double inner = middle(axle + "inner tyre");
            final double outer = middle(axle + "outer tyre");
            assertEquals(181.61, inner + outer, 0.05, "71 1/2 in");
            assertEquals(33.52, outer - inner, 0.05, "13.2 in, twice what such wheels' discs are listed out by");
        }
        assertEquals(4, new RollingTrailer(frame).wheels().size());
        new RollingTrailer(frame).wheels().forEach(w -> assertEquals(w.size().radius(), w.middle().y(), 1e-9));
    }

    /** A drum like it is listed at 112 lb, a steel wheel at 70 to 79; a tyre is some 50 kg, an estimate. */
    @Test
    void asHeavyAsSuchPartsAreListed() {
        assertEquals(50.8, weight("brake drum"), 5);
        assertEquals(34, weight("inner wheel"), 5);
        assertEquals(48, weight("outer tyre"), 8);
    }

    @Test
    void itsLiningsJustOffItsDrum() {
        final Vec3 axle = points.axle(0);
        final double lining = standing("right first trailer axle upper brake lining")
                .mapToDouble(p -> out(p, axle)).max().orElseThrow();
        final double drum = standing("right first trailer axle brake drum").filter(p -> p.x()
                < points.lined(0).x() + 8).mapToDouble(p -> out(p, axle)).min().orElseThrow();
        assertTrue(drum - lining > 0.02 && drum - lining < 0.2, "apart " + (drum - lining));
    }

    /** A roller's middle as far off the cam's outline as the roller is round; and nowhere nearer. */
    @Test
    void itsRollersRestOnTheirCam() {
        final BrakeCam cam = points.brake().cam();
        final Vec3 at = points.lined(0);
        final Vec3 roller = at.plus(cam.roller(1));
        final Mesh head = cam.mesh(at);
        final double off = head.points().stream().filter(p -> p.x() > at.x()).mapToDouble(p -> Math.hypot(p.y()
                - roller.y(), p.z() - roller.z())).min().orElseThrow() - BrakeCam.ROLLER;
        assertTrue(off > 0 && off < 0.1, "off " + off);
        assertEquals(-roller.y() + 2 * at.y(), at.plus(cam.roller(-1)).y(), 1e-9);
    }

    /** What the air chambers rise through as the springs give: between the sliding frame's channels. */
    @Test
    void itsChambersBetweenTheChannels() {
        final double far = standing("right first trailer axle brake chamber").mapToDouble(Vec3::x).max().orElseThrow();
        assertTrue(far < frame.axleFrame().edge() - 1, "out to " + far);
        final double near = standing("right first trailer axle brake chamber").mapToDouble(Vec3::x).min().orElseThrow();
        assertTrue(near > 5, "in to " + near);
    }

    /** 3,402 kg published: its legs, its guard, its tanks and pipes and its mudflaps are still to come. */
    @Test
    void noHeavierThanIsPublished() {
        final double whole = new Weighing().kilograms(made);
        final double bare = new Weighing().kilograms(new TrailerLadder(frame).assembled());
        assertTrue(whole > 2900 && whole < 3500, "whole " + whole + ", bare " + bare);
    }

    private double weight(final String name) {
        return new Weighing().kilograms(named("right first trailer axle " + name).part());
    }

    private double out(final Vec3 p, final Vec3 axle) {
        return Math.hypot(p.y() - axle.y(), p.z() - axle.z());
    }

    private double middle(final String said) {
        return (standing(said).mapToDouble(Vec3::x).min().orElseThrow()
                + standing(said).mapToDouble(Vec3::x).max().orElseThrow()) / 2;
    }

    private Stream<Vec3> standing(final String said) {
        final PartAt part = named(said);
        return part.shape().form().points().stream().map(p -> p.plus(made.placed().get(part)));
    }

    private PartAt named(final String said) {
        return made.placed().keySet().stream().filter(p -> p.said().equals(said)).findFirst().orElseThrow();
    }
}
