package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.LandingLegs;
import melons.innocent.parts.checks.Overlap;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a container trailer stands on, is guarded by and is seen by: its legs clear of everything however far they are
 * wound, and reaching the ground; its guard as low and as wide as the rules ask; its lamps where they ask.
 */
class TrailerFittingsTest {

    /** The most a guard's bar may be over the ground, and may end short of the trailer's side, in the rules. */
    private static final double GUARD_LOW = 56;
    private static final double GUARD_SHORT = 10;
    private final ContainerTrailerFrame frame = new ContainerTrailerFrame();

    @Test
    void itsFeetUpOffTheGroundAndOnItWhenStanding() {
        assertEquals(32.6, least(frame, TrailerLegs.FOOT, Vec3::y), 1e-6);
        assertEquals(0, least(frame.standing(), TrailerLegs.FOOT, Vec3::y), 1e-6);
        assertThrows(IllegalArgumentException.class, () -> new ContainerTrailerFrame(frame.level(), frame.beam(),
                frame.neck(), 0, LandingLegs.TRAVEL + 1, frame.thick()).legs());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, 10, 20, LandingLegs.TRAVEL})
    void itsLegsClearOfAllElseHoweverFarWound(final double down) {
        final Map<PartAt, Vec3> placed = placed(new ContainerTrailerFrame(frame.level(), frame.beam(), frame.neck(), 0,
                down, frame.thick()));
        final List<PartAt> winding = placed.keySet().stream().filter(p -> p.part().name().equals(TrailerLegs.SLIDE)
                || p.part().name().equals(TrailerLegs.FOOT)).toList();
        final List<String> wrong = new ArrayList<>();
        winding.forEach(a -> placed.keySet().stream().filter(b -> b != a && new Overlap(a, placed.get(a), b,
                placed.get(b)).places() > 0).forEach(b -> wrong.add(a.said() + " in " + b.said())));
        assertEquals(4, winding.size());
        assertEquals(List.of(), wrong);
    }

    /** A set of two, with its gears, is listed at 176 lb, 80 kg; these are without, their tubes' walls a guess. */
    @Test
    void itsLegsAboutAsHeavyAsASetIsListed() {
        final double kilograms = Stream.of(TrailerLegs.LEG, TrailerLegs.SLIDE, TrailerLegs.FOOT, TrailerLegs.BRACE,
                TrailerLegs.SHAFT, TrailerLegs.CRANK).mapToDouble(this::weight).sum();
        assertEquals(90, kilograms, 15);
    }

    @Test
    void itsGuardLowEnoughAndWideEnough() {
        assertTrue(least(frame, TrailerGuard.BAR, Vec3::y) < GUARD_LOW);
        assertTrue(least(frame, TrailerGuard.BAR, Vec3::x) < GUARD_SHORT - frame.rear().half());
        assertEquals(least(frame, "", Vec3::z), least(frame, TrailerGuard.BAR, Vec3::z), 1e-6, "nothing behind it");
    }

    /** Five small red ones and four round ones behind; amber ones ahead and halfway; none past its sides. */
    @Test
    void itsLampsWhereTheRulesAskWithinItsWidth() {
        final Map<PartAt, Vec3> placed = placed(frame);
        final List<String> lamps = placed.keySet().stream().map(p -> p.part().name()).filter(n -> n.contains("lamp")
                && !n.contains("box")).toList();
        assertEquals(4 + 3 + 2 + 2 + 2 + 1, lamps.size(), lamps::toString);
        assertTrue(least(frame, "lamp", Vec3::x) > -frame.rear().half());
        assertTrue(least(frame, "lamp", p -> -p.z()) > -frame.front().front());
    }

    /** What all its parts called so weigh. */
    private double weight(final String name) {
        return placed(frame).keySet().stream().filter(p -> p.part().name().equals(name)).mapToDouble(p ->
                new Weighing().kilograms(p.part())).sum();
    }

    private double least(final ContainerTrailerFrame of, final String called, final ToDoubleFunction<Vec3> way) {
        return placed(of).entrySet().stream().filter(e -> e.getKey().part().name().contains(called)).flatMap(e ->
                e.getKey().shape().form().points().stream().map(p -> p.plus(e.getValue()))).mapToDouble(way).min()
                .orElseThrow();
    }

    private Map<PartAt, Vec3> placed(final ContainerTrailerFrame of) {
        return new TrailerLadder(of).assembled().placed();
    }
}
