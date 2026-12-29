package melons.innocent.building.mocks;

import com.example.fxsuite.catalogue.Catalogue;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.existence.Existence;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every house is in the catalogue with its sheet and its mock, and a low building has what is usual of it. */
class HousesMockedTest {

    private final Catalogue catalogue = new Catalogue(new HousesMocked().entries(), new HousesMocked().usual());

    @Test
    void nothingIsWrongWithThemAndALowBuildingHasItsUsual() {
        assertEquals(List.of(), catalogue.problems(Existence.INSTANCE.trees()));
        assertTrue(catalogue.usual(new Buildings.LowBuilding()).isPresent());
        assertEquals(Housing.values().length, catalogue.entries().size());
    }

    @Test
    void eachGivesItsSheetAndAMockMadeToIt() {
        catalogue.entries().forEach(entry -> assertEquals(entry.given(Gives.SHEET, HouseSheet.class).orElseThrow(),
                entry.given(Gives.MOCK, HouseMock.class).orElseThrow().sheet(), entry.name()));
    }
}
