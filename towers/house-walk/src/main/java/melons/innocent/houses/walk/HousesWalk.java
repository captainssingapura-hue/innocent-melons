package melons.innocent.houses.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.figures.walked.Picked;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import melons.innocent.towers.walk.TowersPlace;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Village houses in their variations, walked round and into, by the bot or the robot dog: frames of timber and of
 * concrete, bare and closed in, under roofs whose every tile is laid. A house is entered by the way in in the middle of
 * its front, and one of two storeys has a stair at its left end. With {@code -Dhouses.tiles=false} the tiles are left
 * out and the roofs are their bare decks; {@link Roofed} says what else may be asked of them.
 */
public final class HousesWalk {

    private HousesWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Variations houses = new Variations();
        final Stand stand = new Stand(houses.house(), new Matrix(new Tower(), houses.stood()));
        final InScene setting = new InScene(stand.scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final List<Roofs.Roof> roofs = "false".equals(System.getProperty("houses.tiles")) ? List.of()
                : new Roofs(stand, houses.house()).all();
        new Walk("Village houses: frames of timber and concrete, what closes them in, and tiles laid one by one",
                (card, laid) -> new Roofed(card, laid, new TowersPlace(card, laid, stand, setting::scene, Optional.of(
                        walking)), roofs, setting::scene), new AtWork(setting, walking, scene -> { }).told(new Flying(
                                (x, z) -> 0, "0,18,180,7", new KeptOut(setting), walking, new Picked(
                                        System.getProperty("figure", "bot")).flier()))).run();
    }
}
