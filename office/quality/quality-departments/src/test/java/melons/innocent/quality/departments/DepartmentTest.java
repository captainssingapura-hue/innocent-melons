package melons.innocent.quality.departments;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Who may use whom. */
class DepartmentTest {

    private final Department facility = new Department(Path.of("facilities", "physics", "core-engine"));
    private final Department vehicles = new Department(Path.of("labs", "vehicles", "vh-boat"));
    private final Department parts = new Department(Path.of("labs", "parts", "parts-core"));
    private final Department life = new Department(Path.of("labs", "life", "body-shop"));
    private final Department site = new Department(Path.of("sites", "grounds"));
    private final Department world = new Department(Path.of("worlds", "maps", "map-land"));
    private final Department office = new Department(Path.of("office", "quality"));

    @Test
    void eachMayUseItsOwnAndWhatIsUnderIt() {
        assertTrue(vehicles.mayUse(new Department(Path.of("labs", "vehicles", "land-vehicles", "test-rack"))));
        assertTrue(facility.mayUse(new Department(Path.of("facilities", "foundations", "math"))));
        assertTrue(vehicles.mayUse(facility));
        assertTrue(site.mayUse(vehicles));
        assertTrue(world.mayUse(site));
    }

    @Test
    void noneMayUseWhatIsOverIt() {
        assertFalse(facility.mayUse(life));
        assertFalse(life.mayUse(site));
        assertFalse(site.mayUse(world));
        assertFalse(world.mayUse(office));
    }

    @Test
    void aLabMayUseTheLabsBeforeItAndNoneAfter() {
        assertTrue(vehicles.mayUse(life));
        assertFalse(life.mayUse(vehicles));
    }

    @Test
    void everyOtherLabMayUseThePartsWhichUseNone() {
        Arrays.stream(Lab.values()).filter(one -> one != Lab.PARTS).map(one -> new Department(Path.of("labs",
                one.called()))).forEach(other -> {
                    assertTrue(other.mayUse(parts), other.called());
                    assertFalse(parts.mayUse(other), other.called());
                });
    }

    @Test
    void ofTwoLabsNeverEachMayUseTheOther() {
        final List<Department> labs = Arrays.stream(Lab.values()).map(one -> new Department(Path.of("labs",
                one.called()))).toList();
        labs.forEach(one -> labs.stream().filter(other -> !other.equals(one)).forEach(other -> assertFalse(
                one.mayUse(other) && other.mayUse(one), one.called() + " and " + other.called())));
    }

    @Test
    void labsOnOneStepKnowNothingOfEachOther() {
        final Department landscape = new Department(Path.of("labs", "landscape", "terrain"));
        assertFalse(landscape.mayUse(life));
        assertFalse(life.mayUse(landscape));
    }

    @Test
    void theOfficeMayUseAnything() {
        assertTrue(office.mayUse(facility));
        assertTrue(office.mayUse(life));
        assertTrue(office.mayUse(world));
    }

    @Test
    void aModuleOutsideEveryFolderIsRefused() {
        assertThrows(IllegalStateException.class, () -> new Department(Path.of("lifts", "lift-spec")));
    }

    @Test
    void aLabWithNoStepIsRefused() {
        assertThrows(IllegalStateException.class, () -> new Department(Path.of("labs", "kitchens", "oven")));
    }
}
