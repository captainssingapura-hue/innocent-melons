package melons.innocent.quality.departments;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Who may use whom. */
class DepartmentTest {

    private final Department facility = new Department(Path.of("facilities", "physics", "core-engine"));
    private final Department vehicles = new Department(Path.of("labs", "vehicles", "vh-boat"));
    private final Department life = new Department(Path.of("labs", "life", "body-shop"));
    private final Department site = new Department(Path.of("sites", "grounds"));
    private final Department world = new Department(Path.of("worlds", "campus", "hq"));
    private final Department office = new Department(Path.of("office", "quality"));
    private final Department old = new Department(Path.of("old", "avatar-demo"));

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
    void noLabMayUseAnother() {
        assertFalse(vehicles.mayUse(life));
        assertFalse(life.mayUse(vehicles));
    }

    @Test
    void onlyTheOfficeAndTheOldMayUseWhatIsOld() {
        assertFalse(facility.mayUse(old));
        assertFalse(world.mayUse(old));
        assertTrue(office.mayUse(old));
        assertTrue(old.mayUse(new Department(Path.of("old", "legacy"))));
        assertTrue(old.mayUse(world));
    }

    @Test
    void aModuleOutsideEveryFolderIsRefused() {
        assertThrows(IllegalStateException.class, () -> new Department(Path.of("lifts", "lift-spec")));
    }
}
