package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BumperParts;
import melons.innocent.bodyshop.spec.Bumper;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A bumper: every form closed and none in another, however thick; joined; as wide and as heavy as it may be. */
class BumperMadeTest {

    private static final double LEAST = 0.2;
    /** The widest a truck may be, 102 inches. */
    private static final double LAW = 259.08;

    @Test
    void everyPartTouchingWhatItIsJoinedTo() {
        final BumperMade made = new BumperMade();
        final Stood stood = new Stood(made.assembled());
        assertEquals(List.of(), made.assembled().problems(1e-6));
        assertEquals(List.of(), stood.loose(made.platform(), 0.4));
        assertEquals(13, made.assembled().placed().size());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.45, 1.2})
    void everyFormClosedAndNoneInAnotherHoweverThick(final double thick) {
        Bumper bumper = new Bumper();
        for (final Leaf<?> kind : new BumperParts().tree().leaves()) {
            bumper = bumper.thickened(kind, thick);
        }
        final Stood stood = new Stood(new BumperMade(bumper).assembled());
        stood.closed();
        assertEquals(List.of(), stood.met(LEAST));
    }

    /** A seller says 50 to 80 pounds: 23 to 36 kg. */
    @Test
    void noWiderThanTheLawLetsAndAsHeavyAsSuchAre() {
        final BumperMade made = new BumperMade();
        final double out = new Stood(made.assembled()).forms().values().stream().flatMap(f -> f.points().stream())
                .mapToDouble(Vec3::x).max().orElseThrow();
        assertTrue(2 * out < LAW, "as wide as " + 2 * out);
        final double heavy = made.assembled().placed().keySet().stream()
                .filter(p -> p.part().name().equals(BumperMade.SKIN)).mapToDouble(p -> new Weighing()
                        .kilograms(p.part())).sum();
        assertTrue(heavy > 23 && heavy < 36, "its skin " + heavy + " kg");
    }
}
