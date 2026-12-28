package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.parts.core.Assembled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What covers a cab as it is made, a day cab's and a sleeper's: every part reached, and no further from what it is
 * joined to than its glue is thick; every form closed, none in another or in the cell, however thick; as high and as
 * wide as the references.
 */
@Tag("slow")
class SkinMadeTest {

    private static final double LEAST = 0.2;
    /** How thick its glue is at most, and a hinge's gap. */
    private static final double GLUE = 0.65;
    /** How many parts are inside: sixteen of either seat, and thirteen the driver steers and drives by. */
    private static final int INSIDE = 2 * 16 + 13;
    /** And of a sleeper's bed: seven, and five to either strap. */
    private static final int BED = 7 + 2 * 5;

    @ParameterizedTest
    @EnumSource(CabKind.class)
    void everyPartReachedAndAtWhatItIsJoinedTo(final CabKind kind) {
        final CabMade made = new CabMade(new SafetyCell(kind), true);
        final Assembled built = made.assembled();
        assertEquals(List.of(), built.problems(1e-9));
        assertEquals(new CabMade(new SafetyCell(kind)).assembled().placed().size() + (kind == CabKind.DAY ? 42 : 48)
                + INSIDE + (kind == CabKind.DAY ? 0 : BED), built.placed().size());
        assertEquals(List.of(), new Stood(built).loose(made.platform(new CabStance().in(new Bonnet()
                .hang().rest())), GLUE));
        final var tree = new CabParts().tree();
        assertEquals(tree.under(new CabParts.Skins()).size(), kinds(built, new CabParts.Skins()));
        assertEquals(kind == CabKind.DAY ? 2 : 3, kinds(built, new CabParts.Doors()));
        assertEquals(3, kinds(built, new CabParts.Glazing()));
        assertEquals(4, kinds(built, new CabParts.Hardware()));
        assertEquals(4, kinds(built, new CabParts.Mirrors()));
    }

    @ParameterizedTest
    @EnumSource(CabKind.class)
    void everyFormClosedAndNoneInAnother(final CabKind kind) {
        final Stood said = new Stood(new CabMade(new SafetyCell(kind), true).assembled());
        said.closed();
        assertEquals(List.of(), said.met(LEAST));
        for (final double thick : new double[] {0.1, 0.6}) {
            final Stood stood = new Stood(new CabMade(all(kind, thick), true).assembled());
            stood.closed();
            assertEquals(List.of(), stood.met(LEAST), thick + " cm thick");
        }
    }

    @Test
    void asHighAndAsWideAsTheReferences() {
        for (final Map.Entry<CabKind, Double> high : new TreeMap<>(Map.of(CabKind.DAY, 180.3, CabKind.SLEEPER, 289.0))
                .entrySet()) {
            final Stood stood = new Stood(new CabMade(new SafetyCell(high.getKey()), true).assembled());
            assertEquals(high.getValue(), far(stood, Vec3::y), 0.5, "off the maker's side drawing");
            stood.forms().keySet().removeIf(n -> n.contains("mirror"));
            assertTrue(far(stood, Vec3::x) < 129.5, "half of 102 in, but for its mirrors");
        }
    }

    /** Its sides clear of the posts all the way up, and never out again further up. */
    @Test
    void itsSidesLeanInOnly() {
        final CabSkins skins = new CabSkins(new SafetyCell());
        for (double up = 1; up < 280; up++) {
            assertTrue(skins.out(up) <= skins.out(up - 1), "at " + up);
        }
    }

    private SafetyCell all(final CabKind kind, final double thick) {
        SafetyCell all = new SafetyCell(kind);
        for (final Leaf<?> part : new CabParts().tree().leaves()) {
            if (part.parent() instanceof CabParts.Skins || part.parent() instanceof CabParts.Doors
                    || part.parent() instanceof CabParts.Glazing || part.parent() instanceof CabParts.Hardware
                    || part.parent() instanceof CabParts.Mirrors) {
                all = all.thickened(part, thick);
            }
        }
        return all;
    }

    private long kinds(final Assembled built, final Object parent) {
        return built.placed().keySet().stream().map(p -> p.part().kind().orElseThrow())
                .filter(k -> k.parent().equals(parent)).distinct().count();
    }

    private double far(final Stood stood, final ToDoubleFunction<Vec3> way) {
        return stood.forms().values().stream().flatMap(f -> f.points().stream()).mapToDouble(way).max().orElseThrow();
    }
}
