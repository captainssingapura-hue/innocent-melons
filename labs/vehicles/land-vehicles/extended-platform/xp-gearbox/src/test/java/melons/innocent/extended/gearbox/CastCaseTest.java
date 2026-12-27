package melons.innocent.extended.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A gearbox's casting: closed, as heavy as its skin is thick, and its walls holed. */
class CastCaseTest {

    private static final Spot MIDDLE = new Spot(0, 0);

    @Test
    void aRoundOneHoldsWhatItsSkinDoes() {
        final Mesh form = round(1, List.of()).form();
        assertEquals(0, new Closing().open(form));
        assertEquals(Math.PI * (100 - 81) * 20, new Weighing().volume(form), 20, "a sleeve 20 long, 1 thick");
        assertTrue(new Weighing().volume(round(2, List.of()).form()) > 1.8 * new Weighing().volume(form));
    }

    @Test
    void aHoledWallHeavierThanNoneAndLighterThanAWholeOne() {
        final double none = new Weighing().volume(round(1, List.of()).form());
        final double whole = new Weighing().volume(round(1, List.of(new CastCase.Wall(8, 10, List.of()))).form());
        final double holed = new Weighing().volume(round(1, List.of(new CastCase.Wall(8, 10,
                List.of(new Girdle.Round(MIDDLE, 4))))).form());
        assertEquals(Math.PI * 81 * 2, whole - none, 5);
        assertEquals(Math.PI * 16 * 2, whole - holed, 2);
    }

    @Test
    void refusesOneOfASinglePlace() {
        assertThrows(IllegalArgumentException.class, () -> new CastCase(List.of(new CastCase.Place(0,
                new Girdle(MIDDLE, 10))), MIDDLE, 1, List.of(), List.of(), 72));
    }

    private CastCase round(final double wall, final List<CastCase.Wall> walls) {
        return new CastCase(List.of(new CastCase.Place(0, new Girdle(MIDDLE, 10)), new CastCase.Place(20,
                new Girdle(MIDDLE, 10))), MIDDLE, wall, List.of(), walls, 72);
    }
}
