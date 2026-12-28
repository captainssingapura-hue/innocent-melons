package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.trailer.model.TrailerLadder;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.SlidingAxleFrame;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A container trailer's two axles under their frame, wherever that is slid to: all reached and meeting; as far apart as
 * is published; every spring's end touching the shoe over it; its springs neither flat nor overstrained by what an axle
 * is listed for; and no steel where other steel is.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("slow")
class TrailerAxlesTest {

    private static final double FINE = 0.2;
    /** What an axle is listed for, in newtons, less what it weighs with its wheels, on one of its springs. */
    private static final double LADEN = (10_206 - 700) * 9.81 / 2;
    private final ContainerTrailerFrame frame = new ContainerTrailerFrame();
    private final TrailerPoints points = new TrailerPoints(frame);

    @ParameterizedTest
    @ValueSource(ints = {0, 9, 21})
    void underTheirFrameReachedAndMeeting(final int slid) {
        final RollingTrailer trailer = new RollingTrailer(frame.slid(slid));
        assertEquals(List.of(), trailer.platform().problems());
        assertEquals(List.of(), trailer.assembled().problems(1e-6));
        assertTrue(trailer.assembled().placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
    }

    @Test
    void everyFormOfThemClosed() {
        new RollingTrailer(frame).assembled().placed().keySet().stream().filter(p -> p.side() != Side.LEFT)
                .forEach(p -> assertEquals(0, new Closing().open(p.part().form()), p.part().name()));
    }

    /** 49 inches apart; each hole forward carries both ahead by as much. */
    @Test
    void asFarApartAsIsPublishedAndSlidAHoleAtATime() {
        assertEquals(124.46, points.axle(0).z() - points.axle(1).z(), 1e-9);
        final TrailerPoints ahead = new TrailerPoints(frame.slid(5));
        assertEquals(50.8, ahead.axle(0).z() - points.axle(0).z(), 1e-9);
        assertEquals(50.8, ahead.pivot().z() - points.pivot().z(), 1e-9);
    }

    /** Both ends of each just under their shoes: half a millimetre off at the most, and never in them. */
    @Test
    void everySpringsEndTouchingItsShoe() {
        for (final int which : new int[] {0, 1}) {
            for (final Vec3 shoe : List.of(points.shoeAhead(which), points.shoeBehind(which))) {
                final Mesh spring = points.spring().mesh(points.lying(which));
                final double off = nearest(spring, shoe) - points.round();
                assertTrue(off > -0.05 && off < 0.05, which + ": " + off);
            }
        }
    }

    /** The same on both sides of the lever, so that it stands level when both axles bear alike. */
    @Test
    void itsLeverHeldAlikeAtBothEnds() {
        final Vec3 pivot = points.pivot();
        assertEquals(points.leverShoe(true).z() - pivot.z(), pivot.z() - points.leverShoe(false).z(), 1e-9);
        assertEquals(points.lying(0).curve(), points.lying(1).curve(), 1e-9);
    }

    /** Steel for springs is worked at up to some 750 newtons to the square millimetre, at rest. */
    @Test
    void itsSpringsStiffEnoughForWhatItsAxlesAreListedFor() {
        final SlipperSpring spring = points.spring();
        final double far = points.shoeAhead(0).z() - points.seat(0).z();
        final double given = LADEN / spring.stiffness(far);
        assertTrue(given > 20 && given < 50, given + " mm");
        final double sheet = 10 * spring.thick();
        final double strained = LADEN / 2 * 10 * (far - spring.clamped())
                / (spring.leaves() * 10 * spring.wide() * sheet * sheet / 6);
        assertTrue(strained < 750, strained + " N/mm2");
    }

    /**
     * Whichever hole they are pinned in: nothing that slides or runs in anything else, the frame's own parts too.
     * Those that slide are among themselves the same at every hole, so they are looked at in the first alone.
     */
    @ParameterizedTest
    @MethodSource("holes")
    void noSteelOfOneWhereAnothersIs(final int slid) {
        final List<String> still = new TrailerLadder(frame).still();
        final Map<String, Mesh> now = new TreeMap<>();
        final List<String> running = new ArrayList<>();
        new RollingTrailer(frame.slid(slid)).assembled().placed().forEach((p, at) -> {
            if (p.side() != Side.LEFT) {
                now.put(p.said(), moved(p.shape().form(), at));
                if (!still.contains(p.part().name())) {
                    running.add(p.said());
                }
            }
        });
        final List<String> names = List.copyOf(now.keySet());
        assertEquals(List.of(), IntStream.range(0, names.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, names.size()).filter(j -> running.contains(names.get(i))
                        != running.contains(names.get(j)) || slid == 0 && running.contains(names.get(i)))
                        .mapToObj(j -> met(now, names.get(i), names.get(j))))
                .filter(Objects::nonNull).toList());
    }

    private IntStream holes() {
        return IntStream.range(0, SlidingAxleFrame.HOLES);
    }

    private String met(final Map<String, Mesh> now, final String a, final String b) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        return both < 0.1 ? null : a + " in " + b + ": " + Math.round(both * 10) / 10.0;
    }

    /** How near to a line across, through {@code to}, a form's surface comes, seen from the side. */
    private double nearest(final Mesh mesh, final Vec3 to) {
        double least = Double.POSITIVE_INFINITY;
        for (int t = 0; t < mesh.triangles(); t++) {
            for (int k = 0; k < 3; k++) {
                final Vec3 a = mesh.corner(t, k);
                final Vec3 way = mesh.corner(t, (k + 1) % 3).minus(a);
                final double square = way.y() * way.y() + way.z() * way.z();
                final double share = square < 1e-12 ? 0 : Math.clamp(((to.y() - a.y()) * way.y() + (to.z() - a.z())
                        * way.z()) / square, 0, 1);
                least = Math.min(least, Math.hypot(a.y() + share * way.y() - to.y(), a.z() + share * way.z() - to.z()));
            }
        }
        return least;
    }

    private Mesh moved(final Mesh mesh, final Vec3 to) {
        return new Merged(List.of(new Merged.Placed(mesh, new Mat4(to)))).mesh();
    }
}
