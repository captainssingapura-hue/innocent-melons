package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Apart;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An open cargo bed as it is made, with its panels and without: every part reached and touching what it is joined to,
 * every form closed and none in another; as big as said, no wider than the law lets a truck be; and lifting its panels
 * out taking nothing else away.
 */
class BedMadeTest {

    private static final double FINE = 0.25;
    /** The widest a truck may be, 102 inches. */
    private static final double LAW = 259.08;
    private final CargoBed flat = new CargoBed(new TruckFrame(TruckKind.RIGID));
    private final CargoBed sided = flat.panelled();

    @Test
    void everyPartReachedAndMeetingWhereItIsJoined() {
        assertEquals(91, reached(flat));
        assertEquals(91 + 28 + 40, reached(sided), "28 posts and 40 slats more");
        assertEquals(new BedParts().tree().leaves().size(), new BedMade(sided).assembled().placed().keySet().stream()
                .map(p -> p.part().kind().orElseThrow()).distinct().count(), "of every kind one at least");
    }

    private int reached(final CargoBed bed) {
        final Assembled built = new BedMade(bed).assembled();
        assertEquals(List.of(), new BedMade(bed).platform().problems());
        assertEquals(List.of(), built.problems(1e-9));
        return built.placed().size();
    }

    @Test
    void everyFormClosedAndNoneInAnother() {
        final Platform platform = new BedMade(sided).platform();
        platform.parts().forEach(p -> {
            new Closed(p.form()).checked();
            assertTrue(new Weighing().volume(p.form()) > 0, p.name() + " facing out");
        });
        assertEquals(List.of(), new Overlapping(platform, new BedMade(sided).assembled(), FINE).found(0.5).stream()
                .map(o -> String.format(Locale.ROOT, "%s in %s: %.2f", o.one().said(), o.other().said(), o.volume()))
                .toList());
    }

    @Test
    void eachPartTouchingWhatItIsJoinedToAndHardlyInIt() {
        final Map<String, Mesh> forms = new HashMap<>();
        new BedMade(sided).assembled().placed().forEach((part, at) -> {
            if (part.side() != Side.LEFT) {
                forms.put(part.part().name(), new Mesh(part.part().form().points().stream().map(p -> p.plus(at))
                        .toList(), part.part().form().facings(), part.part().form().corners(),
                        part.part().form().ons()));
            }
        });
        final List<Connection> joined = new BedMade(sided).platform().connections();
        assertEquals(List.of(), joined.parallelStream().filter(c -> new Apart(forms.get(c.carrier().name()),
                forms.get(c.carried().name())).least() > 0.05).map(Connection::name).toList());
        assertEquals(List.of(), joined.parallelStream().filter(c -> new Shared(
                forms.get(c.carrier().name()), forms.get(c.carried().name()), FINE).volume() > 0.5)
                .map(Connection::name).toList());
    }

    @Test
    void asBigAsSaidAndNoWiderThanTheLawLets() {
        final Assembled built = new BedMade(sided).assembled();
        final double wide = far(built, Vec3::x) + far(built, p -> -p.x());
        assertEquals(sided.wide(), wide, 1e-9);
        assertTrue(wide <= LAW, "as wide as " + wide);
        assertEquals(24 * 30.48, sided.size().length(), 1e-9);
        assertEquals(sided.floorUp() + 121.92, far(built, Vec3::y), 1e-9, "its headboard's top");
        assertEquals(0, far(built, p -> -p.y()), 1e-9, "its strips' undersides");
    }

    @Test
    void asHeavyAsItsSectionsSay() {
        final double light = new Weighing().kilograms(new BedMade(flat).assembled());
        final double heavy = new Weighing().kilograms(new BedMade(sided).assembled());
        assertEquals(2_061, light, 5);
        assertEquals(400, heavy - light, 40);
        final double thinner = new Weighing().kilograms(new BedMade(flat.thickened(new BedParts.FloorSheet(), 0.32))
                .assembled());
        assertEquals(2 * 124 * 731.52 * 0.16 * 7.85e-3, light - thinner, 1);
    }

    @Test
    void noneForATractorThatHoldsNoBody() {
        assertThrows(IllegalArgumentException.class, () -> new CargoBed(new TruckFrame(TruckKind.TRACTOR)));
    }

    private double far(final Assembled built, final ToDoubleFunction<Vec3> way) {
        return built.placed().entrySet().stream().flatMap(e -> points(e.getKey()).stream().map(p ->
                p.plus(e.getValue()))).mapToDouble(way).max().orElseThrow();
    }

    private List<Vec3> points(final PartAt part) {
        return part.shape().form().points();
    }
}
