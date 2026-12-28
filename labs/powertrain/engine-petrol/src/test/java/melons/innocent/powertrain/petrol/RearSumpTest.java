package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An oil pan deep behind and shallow ahead: under all of its block, clear of its crank, and room in it for the oil. */
class RearSumpTest {

    private final EngineFigures v8 = new TruckEngines().v8();
    private final RearSump sump = new RearSump(v8, 4, 17, 29, 4);

    @Test
    void underAllOfItsBlockAndAsDeepAsSaid() {
        final Mesh form = sump.part().form();
        assertEquals(-UprightCase.SKIRT, form.points().stream().mapToDouble(Vec3::y).max().orElseThrow(), 1e-9);
        assertEquals(-UprightCase.SKIRT - 17, form.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 1e-9);
        assertEquals(-UprightCase.SKIRT - 4, form.points().stream().filter(p -> p.z() < 28)
                .mapToDouble(Vec3::y).min().orElseThrow(), 1e-9);
        assertEquals(v8.length(), form.points().stream().mapToDouble(Vec3::z).max().orElseThrow(), 1e-9);
        assertTrue(sump.part().kind().isPresent());
    }

    @Test
    void itsCrankTurningClearOfItsFloor() {
        final Part crank = new EngineInternals(v8).platform(true).parts().stream()
                .filter(p -> p.name().endsWith(" crankshaft")).findFirst().orElseThrow();
        assertEquals(0, new Shared(sump.part().form(), crank.form(), 0.2).volume(), 0.02);
        final double swing = new CrankFigures(v8).swing();
        assertTrue(UprightCase.SKIRT + 4 - 0.2 > swing + 0.5, "whichever way it is turned: " + swing);
    }

    /** Such an engine is filled with some 7.6 litres; its oil stands no higher than the shallow end's floor. */
    @Test
    void roomForTheOilInItsDeepEnd() {
        final double across = 2 * new UprightCase(v8, new BlockForm(v8)).skirt() - 0.4;
        final double litres = across * (17 - 4) * (v8.length() - 29 - 2) / 1000;
        assertTrue(litres > 6, "with what is in its galleries and its filter: " + litres);
    }

    @Test
    void refusingOneDeeperAheadOrUnderWhatIsClosed() {
        assertThrows(IllegalArgumentException.class, () -> new RearSump(v8, 17, 4, 29, 4));
        assertThrows(IllegalArgumentException.class, () -> new RearSump(v8, 4, 17, 60, 4));
    }
}
