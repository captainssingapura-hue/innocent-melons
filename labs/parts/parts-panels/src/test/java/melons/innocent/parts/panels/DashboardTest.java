package melons.innocent.parts.panels;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Panels put together, and what of them a hand is on. */
class DashboardTest {

    private final Fitting knob = new Fitting(Fitting.Sort.KNOB, "heading", "HEADING", 0, 0, 4, 4);
    private final PanelSheet one = new PanelSheet("One", 10, 12, List.of(knob));
    private final PanelSheet other = new PanelSheet("Other", 20, 12, List.of(new Fitting(Fitting.Sort.BUTTON, "on", "",
            5, 0, 4, 3)));
    private final DashboardSheet both = new DashboardSheet.Row().with(one).with(other).made();

    private Optional<String> at(final double across, final double up) {
        return both.at(across, up).map(touched -> touched.fitting().wired());
    }

    @Test
    void sideBySideTheyAreOneAndEachIsFoundWhereItWasPut() {
        assertEquals(30.8, both.wide(), 1e-9);
        assertEquals(12, both.high(), 1e-9);
        final double first = both.panels().getFirst().across();
        final double second = both.panels().getLast().across();
        assertEquals(Optional.of("heading"), at(first + 1, 0));
        assertEquals(Optional.of("on"), at(second + 5, 1));
        assertEquals(Optional.empty(), at(second - 5, 1), "a plate alone");
        assertEquals(1, both.at(first + 1, 0).orElseThrow().aside(), 1e-9);
    }

    @Test
    void oneOverAnotherTheyAreOneToo() {
        final DashboardSheet two = both.over(new DashboardSheet.Row().with(one).made());
        assertEquals(30.8, two.wide(), 1e-9);
        assertEquals(24.8, two.high(), 1e-9);
        assertEquals("heading", two.at(0, -6.4).orElseThrow().fitting().wired(), "the lower's, in the middle");
        assertEquals("on", two.at(both.panels().getLast().across() + 5, 6.4).orElseThrow().fitting().wired());
    }

    @Test
    void aLeverHasAMarkAtEachOfItsPlacesAndAHandleThatSlidesFromTheFirstToTheLast() {
        final Fitting lever = new Fitting(Fitting.Sort.LEVER, "flaps", "", 0, 0, 4, 8, 3);
        final List<Piece> pieces = new PanelMock(new PanelSheet("Lever", 10, 12, List.of(lever))).pieces();
        assertEquals(1, pieces.stream().filter(piece -> piece.moves() == Piece.Moves.SLIDES).count());
        assertEquals(0, lever.slid(0.5), 1e-9);
        assertTrue(lever.slid(0) > 2 && lever.slid(0) < 4 && lever.slid(1) == -lever.slid(0));
        assertThrows(IllegalArgumentException.class, () -> new Fitting(Fitting.Sort.KNOB, "k", "", 0, 0, 4, 4, 3));
    }

    @Test
    void whatDoesNotFitOnAPanelOrIsInAnothersPlaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new PanelSheet("Small", 3, 12, List.of(knob)));
        assertThrows(IllegalArgumentException.class, () -> new PanelSheet("Two", 10, 12, List.of(knob, new Fitting(
                Fitting.Sort.LAMP, "lit", "", 1, 1, 2, 2))));
    }

    @Test
    void theMockIsMadeToTheSheetAndStandsOutOfItsPlate() {
        final List<Piece> pieces = new PanelMock(one).pieces();
        final double wide = pieces.getFirst().facets().stream().flatMap(face -> face.corners().stream()).mapToDouble(
                corner -> 2 * corner.x()).max().orElseThrow();
        assertEquals(10, wide, 1e-9);
        assertTrue(pieces.stream().anyMatch(piece -> piece.moves() == Piece.Moves.TURNS && piece.of().equals(
                Optional.of(knob))), "its knob turns");
        assertTrue(pieces.stream().flatMap(piece -> piece.facets().stream()).allMatch(face -> face.out().z() <= 1e-9),
                "nothing faces into it");
    }
}
