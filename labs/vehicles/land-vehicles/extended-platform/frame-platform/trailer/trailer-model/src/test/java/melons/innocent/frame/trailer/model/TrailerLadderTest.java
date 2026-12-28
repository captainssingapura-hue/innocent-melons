package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.checks.Overlap;
import melons.innocent.parts.checks.Reached;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A container trailer's frame as it is made, what its axles hang in under it: every form of it closed; every two pieces
 * that are said to be joined touching where they are; no steel of one where another's is, however thick; as
 * long, as wide and as high as is published; its beams as heavy a metre as is; and no
 * heavier than leaves room for its axles.
 */
@Tag("slow")
class TrailerLadderTest {

    /** How far apart two that slide in each other may be; and two that are welded. */
    private static final double LOOSE = 0.06;
    private static final double TOUCHING = 1e-6;
    private final ContainerTrailerFrame frame = new ContainerTrailerFrame();

    @ParameterizedTest
    @ValueSource(doubles = {0.3, 0.8, 1.2})
    void everyFormOfItClosedAndFacingOut(final double thick) {
        new TrailerLadder(all(thick)).pieces().forEach(piece -> piece.forms().forEach(form -> {
            new Closed(form).checked();
            assertTrue(new Weighing().volume(form) > 0, piece.name());
        }));
    }

    @Test
    void putTogetherEveryPartReachedAndOfSomeKind() {
        final TrailerLadder ladder = new TrailerLadder(frame);
        final Assembled made = ladder.assembled();
        assertEquals(List.of(), ladder.platform().problems());
        assertEquals(List.of(), made.problems(1e-9));
        assertEquals(ladder.pieces().stream().mapToInt(p -> p.paired() ? 2 : 1).sum(), made.placed().size());
        assertTrue(made.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.3, 0.8, 1.2})
    void everyTwoThatAreJoinedTouchingThere(final double thick) {
        final TrailerLadder ladder = new TrailerLadder(all(thick));
        final List<String> apart = new ArrayList<>();
        ladder.platform().connections().forEach(c -> List.of(c.carrier(), c.carried()).forEach(part -> {
            final boolean carrier = part == c.carrier();
            final double off = new Reached(part.form()).from(part.point(carrier ? c.at() : c.to()).at());
            if (off > (c.name().contains("pin") || c.name().contains("landing leg s") || c.name().contains("foot")
                    ? LOOSE : TOUCHING)) {
                apart.add(c.name() + ": " + part.name() + " " + off);
            }
        }));
        assertEquals(List.of(), apart);
    }

    /** Its axles at the rearmost hole, one in the middle and the foremost. */
    @ParameterizedTest
    @CsvSource({"0,0", "0.3,0", "1.2,0", "0,9", "0,21"})
    void noSteelOfOneWhereAnothersIs(final double thick, final int slid) {
        final Map<PartAt, Vec3> placed = new TrailerLadder((thick == 0 ? frame : all(thick)).slid(slid)).assembled()
                .placed();
        final List<PartAt> parts = new ArrayList<>(placed.keySet());
        parts.removeIf(p -> p.side() == Side.LEFT);
        final List<String> wrong = IntStream.range(0, parts.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, parts.size()).mapToObj(j -> {
                    final PartAt a = parts.get(i);
                    final PartAt b = parts.get(j);
                    final int both = new Overlap(a, placed.get(a), b, placed.get(b)).places();
                    return both == 0 ? null : a.said() + " in " + b.said() + ": " + both;
                }).filter(Objects::nonNull)).toList();
        assertEquals(List.of(), wrong);
    }

    /** 53 ft 8 in long, 96 in wide, its pin 36 in behind the bolster, its nose as high as the tractor's coupling. */
    @Test
    void asBigAsIsPublished() {
        final Assembled made = new TrailerLadder(frame).assembled();
        final double front = most(made, Vec3::z);
        assertEquals(1635.8, front + most(made, p -> -p.z()), 0.1);
        assertEquals(243.84, 2 * most(made, Vec3::x), 1e-6);
        assertEquals(243.84, 2 * most(made, p -> -p.x()), 1e-6);
        assertEquals(91.44, frame.front().back(), 1e-9);
        assertEquals(120.3, new TrailerCoupler(frame).under().y(), 1e-9);
        assertEquals(12.07, frame.neck().high() + frame.thick().of(new FrameParts.NeckStrap()), 0.01, "4 3/4 in");
    }

    /** 16 pounds a foot is 23.8 kg a metre, the fillets in its corners that are left out being the rest. */
    @Test
    void itsMainBeamsAsHeavyAsIsPublished() {
        final Part beam = named(ContainerTrailerFrame.MAIN);
        final double metres = (frame.gooseneck().joint() - frame.rear().front()) / 100;
        assertEquals(23.8, new Weighing().kilograms(beam) / metres, 0.6);
    }

    /** The whole chassis is published at 3,402 kg: what is left is its axles' and its wheels'. */
    @Test
    void lessThanTwoThirdsOfWhatTheWholeWeighs() {
        final double kilograms = new Weighing().kilograms(new TrailerLadder(frame).assembled());
        assertEquals(1890, kilograms, 60);
    }

    @Test
    void madeThickerWithinWhatIsBuiltAllElseWhereItWas() {
        final Assembled built = new TrailerLadder(frame).assembled();
        final Assembled thicker = new TrailerLadder(frame).thickened(new FrameParts.ChannelCrossmember(), 0.8)
                .in(built);
        assertEquals(built.placed().size(), thicker.placed().size());
        assertTrue(new Weighing().kilograms(thicker) > new Weighing().kilograms(built) + 80);
    }

    private Part named(final String name) {
        return new TrailerLadder(frame).platform().parts().stream().filter(p -> p.name().equals(name)).findFirst()
                .orElseThrow();
    }

    private double most(final Assembled made, final ToDoubleFunction<Vec3> way) {
        return made.placed().entrySet().stream().flatMap(e -> e.getKey().shape().form().points().stream()
                .map(p -> p.plus(e.getValue()))).mapToDouble(way).max().orElseThrow();
    }

    /** It, every part {@code thick}. */
    private ContainerTrailerFrame all(final double thick) {
        return new ContainerTrailerFrame(frame.level(), frame.beam(), frame.neck(), 0, 0, new Thicknesses(thick));
    }
}
