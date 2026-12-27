package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.BonnetRibs;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A truck's bonnet as it is made: every part reached and touching what it is joined to, every form closed and none in
 * another, however thick and however far it is tipped; no wider than the law lets a truck be; and tipping changing
 * nothing of it but where it is.
 */
@Tag("slow")
class BonnetMadeTest {

    private static final double LEAST = 0.2;
    /** The widest a truck may be, 102 inches. */
    private static final double LAW = 259.08;

    @ParameterizedTest
    @ValueSource(doubles = {0, 25, 60})
    void everyPartTouchingWhatItIsJoinedToHoweverFarTipped(final double tipped) {
        final BonnetMade made = new BonnetMade(new Bonnet().tipped(tipped));
        final Stood stood = new Stood(made.assembled());
        assertEquals(tipped == 0 ? 0 : 4, made.assembled().problems(1e-9).size(), "its rests, that stay on the cab");
        assertEquals(List.of(), stood.loose(made.platform(), 0.2));
        assertEquals(List.of(), stood.met(LEAST));
        assertEquals(tipped == 0 ? 24 : 20, made.assembled().placed().size(), "not those once open");
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.45, 1.2})
    void everyFormClosedAndNoneInAnotherHoweverThick(final double thick) {
        Bonnet bonnet = new Bonnet();
        for (final Leaf<?> kind : new BonnetParts().tree().leaves()) {
            bonnet = bonnet.thickened(kind, thick);
        }
        final Stood stood = new Stood(new BonnetMade(bonnet).assembled());
        stood.closed();
        assertEquals(List.of(), stood.met(LEAST));
    }

    @Test
    void noWiderThanTheLawLetsAndAsHeavyOpenAsShut() {
        final Stood shut = new Stood(new BonnetMade().assembled());
        final double out = shut.forms().values().stream().flatMap(f -> f.points().stream()).mapToDouble(Vec3::x).max()
                .orElseThrow();
        assertTrue(2 * out < LAW, "as wide as " + 2 * out);
        final Mesh open = new Stood(new BonnetMade(new Bonnet().tipped(Bonnet.OPEN)).assembled()).forms()
                .get(BonnetMade.SHELL);
        assertEquals(new Weighing().volume(shut.forms().get(BonnetMade.SHELL)), new Weighing().volume(open), 1e-3);
    }

    /** Its ribs symmetrical, and as many places on each. */
    @Test
    void itsRibsTheSameOnBothSides() {
        final BonnetRibs ribs = new Bonnet().ribs();
        for (final double at : ribs.along()) {
            final List<Place> over = ribs.over(at);
            assertEquals(ribs.over(ribs.nose()).size(), over.size());
            for (int k = 0; k < over.size(); k++) {
                assertEquals(0, over.get(k).mirrored().minus(over.get(over.size() - 1 - k)).length(), 1e-9);
            }
        }
    }

    @Test
    void noneTippedFurtherThanItGoes() {
        assertThrows(IllegalArgumentException.class, () -> new Bonnet().tipped(Bonnet.OPEN + 1));
        assertThrows(IllegalArgumentException.class, () -> new Bonnet().tipped(-1));
    }
}
