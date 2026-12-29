package melons.innocent.plants.mocks;

import com.example.fxsuite.catalogue.Catalogue;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.existence.Existence;
import com.example.fxsuite.existence.Plants;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every plant is in the catalogue with its sheet and its mock, and every kind has what is usual of it. */
class PlantsCataloguedTest {

    private final Catalogue catalogue = new Catalogue(new PlantsCatalogued().entries(), new PlantsCatalogued().usual());

    @Test
    void nothingIsWrongWithThemAndEveryKindHasItsUsual() {
        assertEquals(List.of(), catalogue.problems(Existence.INSTANCE.trees()));
        Plants.TREE.leaves().forEach(kind -> assertTrue(catalogue.usual(kind).isPresent(), kind.title()));
        assertEquals(Growing.values().length, catalogue.entries().size());
    }

    @Test
    void eachGivesItsSheetAndAMockMadeToIt() {
        catalogue.entries().forEach(entry -> assertEquals(entry.given(Gives.SHEET, PlantSheet.class).orElseThrow(),
                entry.given(Gives.MOCK, PlantMock.class).orElseThrow().sheet(), entry.name()));
    }

    @Test
    void whatIsPushedThroughIsNoGroundCover() {
        assertEquals(new Plants.Shrub(), Growing.MAIZE.kind());
        assertEquals(new Plants.Shrub(), Growing.TOMATO.kind());
        assertEquals(new Plants.GroundCover(), Growing.CABBAGE.kind());
    }
}
