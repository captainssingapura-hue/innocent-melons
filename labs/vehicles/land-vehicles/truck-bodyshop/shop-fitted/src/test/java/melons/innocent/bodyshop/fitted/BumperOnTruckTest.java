package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BumperParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A bumper on a whole truck, its bonnet over it: everything reached, and nothing in the bumper nor in any lamp ahead,
 * the bonnet shut or tipped as far as it goes.
 */
@Tag("slow")
class BumperOnTruckTest {

    private static final double FINE = 0.3;
    private static final double NONE = 0.2;
    /** How many there are, but for the left ones: eight of the bumper, five in the wing, and what lights the back. */
    private static final int LEAST = 13;

    @ParameterizedTest
    @CsvSource({"TRACTOR, 0", "TRACTOR, 20", "TRACTOR, 60", "RIGID, 0", "RIGID, 60"})
    void everythingReachedAndNothingInIt(final TruckKind kind, final double tipped) {
        final TruckFrame frame = new TruckFrame(kind);
        final Assembled made = new BonnetOnTruck(frame, new Bonnet().tipped(tipped)).on(new BumperOnTruck(frame)
                .joined(new CabOnFrame(frame).skinned().joined(new TruckChassis(frame).made().platform())));
        assertEquals(List.of(), made.problems(1e-6));
        final Map<PartAt, Mesh> forms = new LinkedHashMap<>();
        made.placed().forEach((part, at) -> forms.put(part, standing(part, at)));
        final List<PartAt> its = forms.keySet().stream().filter(p -> p.side() != Side.LEFT && ahead(p, made)).toList();
        assertEquals(LEAST, its.size());
        assertEquals(List.of(), its.parallelStream().flatMap(a -> forms.keySet().stream().filter(b -> !b.equals(a))
                .filter(b -> new Shared(forms.get(a), forms.get(b), FINE).volume() > NONE)
                .map(b -> a.said() + " in " + b.said())).toList(), "tipped " + tipped);
    }

    /** Whether it is of the bumper, or a lamp ahead of the front axle. */
    private boolean ahead(final PartAt part, final Assembled made) {
        return part.part().kind().filter(k -> k.parent() instanceof BumperParts.Facing
                || k.parent() instanceof BumperParts.Holding
                || k.parent() instanceof ServiceParts.Signs && made.at(part).z() > 0).isPresent();
    }

    private Mesh standing(final PartAt part, final Vec3 at) {
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners(),
                form.ons());
    }
}
