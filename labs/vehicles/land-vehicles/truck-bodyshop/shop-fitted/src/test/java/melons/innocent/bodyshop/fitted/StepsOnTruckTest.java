package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.existences.StepParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Steps, mirrors, handles and hinges on a whole truck, on both sides, for what is beside its rails is not the same on
 * the one as on the other: everything reached, and nothing in any of them, the bonnet shut or tipped as far as it goes.
 */
@Tag("slow")
class StepsOnTruckTest {

    private static final double FINE = 0.3;
    private static final double NONE = 0.2;
    /** Eight of the steps, fourteen of the hinges and handles, eight of the mirrors. */
    private static final int LEAST = 30;

    @ParameterizedTest
    @CsvSource({"TRACTOR, DAY, 0", "TRACTOR, SLEEPER, 0", "TRACTOR, DAY, 60", "RIGID, DAY, 0"})
    void everythingReachedAndNothingInIt(final TruckKind kind, final CabKind cab, final double tipped) {
        final TruckFrame frame = new TruckFrame(kind).carrying(cab);
        final Assembled made = new BonnetOnTruck(frame, new Bonnet().tipped(tipped)).on(new StepsOnTruck(frame)
                .joined(new CabOnFrame(frame).skinned().joined(new TruckChassis(frame).made().platform())));
        assertEquals(List.of(), made.problems(1e-6));
        final Map<PartAt, Mesh> forms = new LinkedHashMap<>();
        made.placed().forEach((part, at) -> forms.put(part, standing(part, at)));
        final List<PartAt> its = forms.keySet().stream().filter(this::looked).toList();
        assertEquals(LEAST, its.size());
        assertEquals(List.of(), its.parallelStream().flatMap(a -> forms.keySet().stream().filter(b -> !b.equals(a))
                .filter(b -> new Shared(forms.get(a), forms.get(b), FINE).volume() > NONE)
                .map(b -> a.said() + " in " + b.said())).toList(), kind + " " + cab + " tipped " + tipped);
    }

    private boolean looked(final PartAt part) {
        return part.part().kind().filter(k -> new StepParts().tree().leaves().contains(k)
                || k.parent() instanceof CabParts.Hardware || k.parent() instanceof CabParts.Mirrors).isPresent();
    }

    private Mesh standing(final PartAt part, final Vec3 at) {
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners(),
                form.ons());
    }
}
