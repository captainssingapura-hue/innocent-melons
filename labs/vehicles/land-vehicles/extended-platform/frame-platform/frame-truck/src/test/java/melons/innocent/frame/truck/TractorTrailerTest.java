package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A tractor and its trailer, coupled: every part of both reached, all their wheels on one ground; the trailer clear of
 * the tractor however far it is turned, and tipped as far as the standard for such couplings asks: six degrees nose
 * down and seven nose up.
 */
@Tag("slow")
class TractorTrailerTest {

    /** How finely parts in each other are looked for, and how much is none, in cubic centimetres. */
    private static final double FINE = 0.5;
    private static final double NONE = 0.5;
    /** How far the trailer's own parts reach over and under its coupling that can come near the tractor. */
    private static final double NEAR = 420;
    private static final TractorTrailer COUPLED = new TractorTrailer();
    private static final List<Solid> TRACTOR = solids(COUPLED.tractor().assembled());
    private static final List<Solid> TRAILER = trailer();

    /** A part where it stands, and between what it is. */
    private record Solid(String name, Group group, Mesh form, Vec3 least, Vec3 most) {

        Solid(final String name, final Group group, final Mesh form) {
            this(name, group, form, new Vec3(end(form, Vec3::x, -1), end(form, Vec3::y, -1), end(form, Vec3::z, -1)),
                    new Vec3(end(form, Vec3::x, 1), end(form, Vec3::y, 1), end(form, Vec3::z, 1)));
        }

        private static double end(final Mesh form, final ToDoubleFunction<Vec3> way, final int side) {
            return side * form.points().stream().mapToDouble(p -> side * way.applyAsDouble(p)).max().orElseThrow();
        }

        boolean near(final Solid other) {
            return least.x() < other.most.x() && other.least.x() < most.x() && least.y() < other.most.y()
                    && other.least.y() < most.y() && least.z() < other.most.z() && other.least.z() < most.z();
        }

        Solid moved(final UnaryOperator<Vec3> way) {
            return new Solid(name, group, new Mesh(form.points().stream().map(way).toList(), form.facings(),
                    form.corners()));
        }
    }

    @Test
    void everyPartOfBothReachedAndNoTwoCalledAlike() {
        final Assembled made = COUPLED.assembled();
        assertEquals(List.of(), COUPLED.platform().problems());
        assertEquals(List.of(), made.unreached());
        assertEquals(COUPLED.tractor().assembled().placed().size() + COUPLED.trailer().assembled().placed().size(),
                made.placed().size());
        assertEquals(made.placed().size(), COUPLED.turned(40).assembled().placed().size());
    }

    @Test
    void allTheirTyresOnOneGround() {
        for (final double turned : new double[] {0, 40}) {
            final List<Solid> tyres = solids(COUPLED.turned(turned).assembled()).stream().filter(s -> s.group()
                    == Group.TYRES).toList();
            assertEquals(2 + 8 + 8, tyres.size());
            tyres.forEach(t -> assertEquals(0, t.least().y(), 0.3, t.name()));
        }
    }

    /** More than nought, its rear to the left; and it as long as it was, about its pin. */
    @Test
    void turnedTheWayItSays() {
        final double back = COUPLED.pin().z() - end(COUPLED.assembled());
        final List<Solid> square = solids(COUPLED.turned(90).assembled()).stream().filter(s -> s.name()
                .equals("rear guard bar")).toList();
        assertEquals(-back, square.getFirst().least().x(), 0.01);
        assertThrows(IllegalArgumentException.class, () -> COUPLED.turned(91));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, 15, -15, 30, -30, 45, -45, 60, -60, 90, -90})
    void clearOfTheTractorHoweverFarTurned(final double turned) {
        assertEquals(List.of(), met(turned, 0));
    }

    @ParameterizedTest
    @CsvSource({"0,7", "10,7", "-10,7", "20,7", "-20,7", "35,7", "-35,7", "0,-6", "20,-6", "-20,-6", "35,-6", "-35,-6"})
    void clearOfItTippedAsFarAsAsked(final double turned, final double noseUp) {
        assertEquals(List.of(), met(turned, noseUp));
    }

    /**
     * What of the trailer is in what of the tractor, that turned and its nose tipped up so far, both in degrees. The
     * fifth wheel rocks with it, so is left out where it is tipped.
     */
    private List<String> met(final double turned, final double noseUp) {
        final Hinge rocks = new Hinge(COUPLED.pin(), new Vec3(-1, 0, 0));
        final Hinge turns = new Hinge(COUPLED.pin(), new Vec3(0, 1, 0));
        final List<Solid> its = TRAILER.stream().map(s -> s.moved(p -> turns.turned(rocks.turned(p,
                Math.toRadians(noseUp)), Math.toRadians(turned)))).toList();
        return its.parallelStream().flatMap(a -> TRACTOR.stream().filter(b -> noseUp == 0 || b.group()
                != Group.COUPLING).filter(a::near).filter(b -> new Shared(a.form(), b.form(), FINE).volume() > NONE)
                .map(b -> a.name() + " in the tractor's " + b.name())).toList();
    }

    /** What of the trailer can come near the tractor, coupled straight behind it. */
    private static List<Solid> trailer() {
        final List<String> its = COUPLED.trailer().platform().parts().stream().map(Part::name).toList();
        final Assembled made = COUPLED.assembled();
        return made.placed().keySet().stream().filter(p -> its.contains(p.part().name())).map(p -> solid(made, p))
                .filter(s -> s.most().z() > COUPLED.pin().z() - NEAR).toList();
    }

    private static List<Solid> solids(final Assembled made) {
        return made.placed().keySet().stream().map(p -> solid(made, p)).toList();
    }

    private static Solid solid(final Assembled made, final PartAt part) {
        final Vec3 at = made.at(part);
        return new Solid(part.said(), part.part().group(), part.shape().form()).moved(p -> p.plus(at));
    }

    private static double end(final Assembled made) {
        return Stream.of(made).flatMap(m -> solids(m).stream()).mapToDouble(s -> s.least().z()).min().orElseThrow();
    }
}
