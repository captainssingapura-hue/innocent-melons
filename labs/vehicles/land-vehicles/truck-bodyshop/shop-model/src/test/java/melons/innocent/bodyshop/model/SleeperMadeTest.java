package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A cab's safety cell with a box behind it to sleep in, as it is made: every bar and plate reached and touching what it
 * is joined to, every form closed and none in another, however thick; open from the seats to the bed; and as long as
 * its maker prints.
 */
class SleeperMadeTest {

    private static final double LEAST = 0.2;
    private final SafetyCell cell = new SafetyCell(CabKind.SLEEPER);

    @Test
    void everyPartReachedAndTouchingWhatItIsJoinedTo() {
        final CellMade made = new CellMade(cell);
        final Assembled built = made.assembled();
        assertEquals(List.of(), made.platform().problems());
        assertEquals(List.of(), built.problems(1e-9));
        assertEquals(67, built.placed().size());
        assertEquals(List.of(), new Stood(built).loose(made.platform(), 0.1));
        final CabParts parts = new CabParts();
        assertEquals(parts.tree().under(new CabParts.SleeperFrame()).size(), built.placed().keySet().stream()
                .map(p -> p.part().kind().orElseThrow()).filter(k -> k.parent() instanceof CabParts.SleeperFrame)
                .distinct().count(), "of every kind one at least");
        assertTrue(built.placed().keySet().stream().noneMatch(p -> p.part().is(new CabParts.BackPost())));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.4, 1.2})
    void everyFormClosedAndNoneInAnother(final double thick) {
        SafetyCell all = cell;
        for (final Leaf<?> kind : new CabParts().tree().leaves()) {
            all = all.thickened(kind, thick);
        }
        final Stood stood = new Stood(new CellMade(all).assembled());
        stood.closed();
        assertEquals(List.of(), stood.met(LEAST));
    }

    @Test
    void asLongAndAsHighAsTheReferences() {
        final Stood stood = new Stood(new CellMade(cell).assembled());
        assertEquals(-130, -far(stood, p -> -p.z()), 1e-6);
        final double top = far(stood, Vec3::y);
        assertTrue(top > 280 && top < 289, "under its roof: " + top);
        assertEquals(303, new Weighing().kilograms(new CellMade(cell).assembled()), 3, "kilograms");
    }

    private double far(final Stood stood, final ToDoubleFunction<Vec3> way) {
        return stood.forms().values().stream().flatMap(f -> f.points().stream()).mapToDouble(way).max().orElseThrow();
    }
}
