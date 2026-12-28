package melons.innocent.bodyshop.model;

import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.FrontWall;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A cab as far as it is made, its safety cell with the front wall on it: every part reached and touching what it is
 * joined to, every form closed and none in another, however thick; and as heavy as the two are.
 */
class CabMadeTest {

    /** What is no more than a corner's plate laid not quite square on a bar, in cubic centimetres. */
    private static final double LEAST = 0.2;

    @Test
    void everyPartReachedAndTouchingWhatItIsJoinedTo() {
        final CabMade made = new CabMade();
        assertEquals(List.of(), made.platform(new CabStance().in(new Bonnet().hang().rest())).problems());
        final Assembled built = made.assembled();
        assertEquals(List.of(), built.problems(1e-9));
        assertEquals(new CellMade().assembled().placed().size() + 4, built.placed().size(), "four sheets more");
        final var tree = new CabParts().tree();
        assertEquals(tree.leaves().size() - tree.under(new CabParts.SleeperFrame()).size()
                - tree.under(new CabParts.Skins()).size() - tree.under(new CabParts.Doors()).size()
                - tree.under(new CabParts.Glazing()).size() - tree.under(new CabParts.Hardware()).size()
                - tree.under(new CabParts.Mirrors()).size(), built.placed().keySet().stream()
                .map(p -> p.part().kind().orElseThrow()).distinct().count(), 
                "of every kind but a sleeper's and its covering's one at least");
        assertEquals(List.of(), new Stood(built).loose(made.platform(new CabStance().in(new Bonnet().hang().rest())),
                0.1));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.4, 1.2})
    void everyFormClosedAndNoneInAnother(final double thick) {
        final Stood stood = new Stood(new CabMade(new SafetyCell().thickened(new CabParts.WallSheet(), thick)
                .thickened(new CabParts.EngineCover(), thick)).assembled());
        stood.closed();
        assertEquals(List.of(), stood.met(LEAST));
    }

    @Test
    void asHeavyAsTheCellAndItsSheets() {
        final double wall = new Weighing().kilograms(new CabMade().assembled())
                - new Weighing().kilograms(new CellMade().assembled());
        assertEquals(11, wall, 1, "kilograms");
        final FrontWall figures = new FrontWall(new SafetyCell());
        assertEquals(figures.hoopTop(), 66.5, 5, "its middle sheet begins on the hoop");
    }
}
