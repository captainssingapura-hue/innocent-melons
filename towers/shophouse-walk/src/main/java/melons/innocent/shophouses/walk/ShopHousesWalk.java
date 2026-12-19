package melons.innocent.shophouses.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import melons.innocent.testkit.umbrella.AtWork;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import melons.innocent.towers.walk.TowersPlace;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Rows of shop houses in their variations, walked round and into: storeys, arcades, finishes, sizes and shear walls,
 * a line of the grid to each, every unit of every row let. A shop is entered by its way in, in the middle of its
 * front.
 */
public final class ShopHousesWalk {

    private ShopHousesWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Variations rows = new Variations();
        final Stand stand = new Stand(rows.kind(), new Matrix(new Tower(), rows.stood()));
        final Tenants tenants = rows.tenants();
        final InScene setting = new InScene(tenants.into(stand.scene().changes()).scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("Shop houses: rows of structure on shear walls, every unit let, in their storeys, arcades, finishes,"
                + " sizes and walls", (card, laid) -> new TowersPlace(card, laid, List.of(stand, tenants.stand()),
                setting::scene, Optional.of(walking), true), new AtWork(setting, walking, scene -> { }).told(
                        new Flying((x, z) -> 0, "0,-45,0,12", new KeptOut(setting), walking))).run();
    }
}
