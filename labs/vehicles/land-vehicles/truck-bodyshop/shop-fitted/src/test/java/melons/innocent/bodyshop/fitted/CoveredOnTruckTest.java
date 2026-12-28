package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A cab with its skins on and its inside in, on whole trucks under their bonnets: all reached, and nothing of the truck
 * in either.
 */
@Tag("slow")
class CoveredOnTruckTest {

    private static final double FINE = 0.2;
    private static final double NONE = 0.2;

    @Test
    void aSleeperOnATractorItsBonnetShutOrTipping() {
        final TruckFrame frame = new TruckFrame(TruckKind.TRACTOR).carrying(CabKind.SLEEPER);
        clear(frame, 0);
        clear(frame, 5);
        clear(frame, Bonnet.OPEN);
    }

    @Test
    void aDayCabOnEither() {
        clear(new TruckFrame(TruckKind.TRACTOR), 0);
        clear(new TruckFrame(TruckKind.RIGID), 0);
        clear(new TruckFrame(TruckKind.RIGID), Bonnet.OPEN);
    }

    private void clear(final TruckFrame frame, final double tipped) {
        final Assembled made = new BonnetOnTruck(frame, new Bonnet().tipped(tipped)).on(new CabOnFrame(frame).skinned()
                .joined(new TruckChassis(frame).made().platform()));
        assertEquals(List.of(), made.problems(1e-6));
        final Map<PartAt, Mesh> forms = new LinkedHashMap<>();
        made.placed().keySet().forEach(p -> forms.put(p, at(made, p)));
        final List<PartAt> all = List.copyOf(forms.keySet());
        assertEquals(List.of(), all.parallelStream().filter(p -> p.side() != Side.LEFT && covers(p)).flatMap(a -> all
                .stream().filter(b -> !covers(b))
                .filter(b -> new Shared(forms.get(a), forms.get(b), FINE).volume() > NONE)
                .map(b -> a.said() + " in " + b.said())).toList(), "tipped " + tipped);
    }

    private boolean covers(final PartAt part) {
        return part.part().kind().filter(k -> k.parent() instanceof CabParts.Skins
                || k.parent() instanceof CabParts.Doors || k.parent() instanceof CabParts.Glazing
                || new InsideParts().tree().leaves().contains(k)).isPresent();
    }

    private Mesh at(final Assembled made, final PartAt part) {
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(made.at(part))).toList(), form.facings(),
                form.corners(), form.ons());
    }
}
