package melons.innocent.extended.stores;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a vehicle runs on, each part to its own figures: closed, and holding and weighing what it should. */
class StoresTest {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private final Tank tank = new Tank("tank", new Vec3(80, 70, -300), 150, new Section(60, 60, 2), 4, 0.3,
            new Made(Material.ALUMINIUM, true), List.of(new Neck(new Vec3(80, 100, -250), UP, 4, 4, true)));
    private final HoldingStraps straps = new HoldingStraps("straps", List.of(new Spot(-40, 0), new Spot(-40, 40),
            new Spot(40, 40), new Spot(40, 0)), List.of(-20.0, 20.0), 5, 0.25, 3);
    private final BatteryBox box = new BatteryBox("box", new Vec3(0, 90, -390), 4, new Battery.Size(), 0.25, 0.15);

    @Test
    void everyFormClosedAndFacingOut() {
        final List<Mesh> all = new ArrayList<>(tank.meshes());
        all.addAll(straps.meshes());
        all.addAll(box.meshes());
        all.addAll(box.lid());
        box.batteries().forEach(b -> all.addAll(b.meshes()));
        box.batteries().forEach(b -> all.addAll(b.plates()));
        for (final Mesh mesh : all) {
            assertEquals(0, new Closing().open(mesh));
            assertTrue(new Weighing().volume(mesh) > 0);
        }
    }

    /** As much as a drum as long and as round inside, but for its edges. */
    @Test
    void aTankHoldingWhatADrumOfItsSizeDoes() {
        final double drum = Math.PI * 29.7 * 29.7 * 149.4 / 1000;
        assertTrue(tank.litres() < drum && tank.litres() > 0.98 * drum, tank.litres() + " of " + drum);
    }

    @Test
    void aBatteryAsHeavyAsItsListedOne() {
        final Battery battery = box.batteries().getFirst();
        final double kilograms = new Weighing().kilograms(battery.part()) + new Weighing().kilograms(battery.inside());
        assertEquals(30.2, kilograms, 1);
    }

    /** One close by the next, all within the walls. */
    @Test
    void theBatteriesSideBySideInTheirBox() {
        final List<Battery> all = box.batteries();
        assertEquals(4, all.size());
        assertEquals(17.1, all.get(0).foot().z() - all.get(1).foot().z(), 1e-9);
        assertEquals(-390, (all.getFirst().foot().z() + all.getLast().foot().z()) / 2, 1e-9);
        assertTrue(box.outside().z() - 2 * box.wall() > 4 * 17.1);
        assertTrue(box.outside().y() - 2 * box.wall() > 24.1);
    }

    @Test
    void eachPartOfItsKindStandingWhereItWasMade() {
        final Vec3 under = new Vec3(80, 40, -300);
        final Part part = tank.part(new ServiceParts.FuelTank(), true, Map.of("under", under));
        assertTrue(part.paired() && part.is(new ServiceParts.FuelTank()));
        final double low = part.form().points().stream().mapToDouble(Vec3::y).min().orElseThrow();
        assertEquals(0, low, 0.05);
        assertTrue(box.lidPart().is(new ServiceParts.BatteryBoxLid()));
    }
}
