package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An earthwork under an area, on a hillside that it is partly in and partly over. */
class FormationTest {

    private static final double DATUM = 7_000;

    private record Hillside() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 + 0.1 * along;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Hillside(), 400_000, 400_000, 100_000, 1_000);
    private final Area under = new Area(List.of(at(-900, -900), at(900, -900), at(900, 200), at(200, 200), at(200, 900),
            at(-900, 900)));
    private final Formation work = new ProposedFormation("a corner", under, land, DATUM).found();

    private Spot at(final double across, final double along) {
        return new Spot(across, DATUM + 5_000, along);
    }

    @Test
    void oneIsProposedThatFits() {
        assertEquals(List.of(), new FittedFormation(work, under, land, DATUM).problems());
        assertEquals("a corner", work.of());
        assertEquals(List.of(new Part("a corner", 0, Formation.WHOLE)), work.supports());
    }

    @Test
    void oneThatDoesNotFitIsFound() {
        final Sides.Side scant = new Sides.Side(1, 0.1);
        final Formation narrow = new Formation("narrow", "a corner", scant, scant, 0.1);
        final List<String> problems = new FittedFormation(narrow, under, land, DATUM).problems();
        assertTrue(problems.stream().anyMatch(one -> one.startsWith("where it is dug")), problems.toString());
        assertTrue(problems.stream().anyMatch(one -> one.startsWith("where it is banked")), problems.toString());
        assertTrue(problems.stream().anyMatch(one -> one.startsWith("its earth ends")), problems.toString());
    }

    @Test
    void itIsReadAsItIsWritten() {
        final String text = new SupportingText().text(work, "Found on a hillside.");
        assertEquals(List.of(work), new SupportingText().all(text));
        assertThrows(IllegalArgumentException.class, () -> new SupportingText().read(text + "left 0 1 1 1 1\n"));
        assertThrows(IllegalArgumentException.class, () -> new SupportingText().read("formation bare\n"));
    }
}
