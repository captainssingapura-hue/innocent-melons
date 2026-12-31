package melons.innocent.grounds.leaves;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.grounds.climate.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is known of one place: what is no leaf is refused by its name, and what is not said is as is usual. */
class LandLeavesTest {

    private final NaturalLand land = new NaturalLand();
    private final LandLeaves said = new LandLeaves(new Location(46.7, 12.1), new Extent("somewhere", 2_000, 1_000),
            new PlaceCharacter(9_999, 2_400, 2_000, Rock.DOLOMITE, WoodsKind.ALPINE, CropsKind.UNSAID));

    private HeightGrid level(final double over) {
        return new HeightGrid(new Points(0, 0, 100, 2, 2), over, new Figures(1, 2, 3, 4));
    }

    @Test
    void whatIsNotSaidIsAsIsUsualAndWhatHasToBeIsMissedByItsName() {
        assertFalse(said.cover().known() || said.trees().known());
        assertEquals(new RunningWaters(), said.running());
        final String missed = assertThrows(IllegalStateException.class, said::ground).getMessage();
        assertTrue(missed.contains(land.ground().name()), missed);
        assertEquals(level(1_000), said.with(land.ground(), level(1_000)).ground());
    }

    @Test
    void whatIsNoLeafOrOfAnotherKindIsRefusedByItsName() {
        final Attribute none = new Attribute(new Kind("natural land"), "colour of the sky");
        final String refused = assertThrows(IllegalArgumentException.class, () -> said.with(none, level(0)))
                .getMessage();
        assertTrue(refused.contains("colour of the sky"), refused);
        assertThrows(IllegalArgumentException.class, () -> said.with(land.cover(), level(0)));
    }

    @Test
    void finerHeightsAreCountedFromTheLevelTheOthersAre() {
        final LandLeaves ground = said.with(land.ground(), level(1_000));
        assertEquals(1, ground.with(land.finer(), new FinerHeights(List.of(level(1_000)))).finer().grids().size());
        assertThrows(IllegalArgumentException.class, () -> ground.with(land.finer(), new FinerHeights(List.of(level(
                0)))));
    }

    @Test
    void theSameIsSaidOfTwoPlacesWhereTheFiguresAreTheSame() {
        assertEquals(said.with(land.ground(), level(5)), said.with(land.ground(), level(5)));
        assertFalse(said.with(land.ground(), level(5)).equals(said.with(land.ground(), level(6))));
    }

    @Test
    void whatCoversASpotIsItsSquaresAndNothingIsSaidBeyondThem() {
        final CoverGrid cover = new CoverGrid(-12_000, 24_000, 2, 2, new Numbers((byte) 10, (byte) 80, (byte) 95,
                (byte) 0));
        final double middle = 0.5 / CoverGrid.SQUARES;
        final double next = 1.5 / CoverGrid.SQUARES;
        assertEquals(Cover.TREES, cover.at(2 + middle, -1 + middle));
        assertEquals(Cover.WATER, cover.at(2 + middle, -1 + next));
        assertEquals(Cover.MANGROVE, cover.at(2 + next, -1 + middle));
        assertEquals(Cover.NONE, cover.at(2 + next, -1 + next));
        assertEquals(Cover.NONE, cover.at(2 - middle, -1 + middle));
        assertEquals(Cover.NONE, cover.at(2 + middle, 1));
    }

    @Test
    void whatCannotBeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new CoverGrid(0, 0, 1, 1, new Numbers((byte) 11)));
        assertThrows(IllegalArgumentException.class, () -> new CoverGrid(0, 0, 2, 1, new Numbers((byte) 10)));
        assertThrows(IllegalArgumentException.class, () -> new Figures(1, Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Points(0, 0, 0, 2, 2));
        assertThrows(IllegalArgumentException.class, () -> new Points(0, 0, 1, 100_000, 100_000));
        assertThrows(IllegalArgumentException.class, () -> new HeightGrid(new Points(0, 0, 1, 2, 2), 0,
                new Figures(1)));
        assertThrows(IllegalArgumentException.class, () -> new Extent("nowhere", 0, 5));
        assertThrows(IllegalArgumentException.class, () -> new StandingWater("lake", List.of(), 5));
    }

    @Test
    void figuresAreNotChangedByWhoeverHadThemBefore() {
        final float[] had = {1, 2};
        final Figures figures = new Figures(had);
        had[0] = 9;
        assertEquals(1, figures.at(0));
    }
}
