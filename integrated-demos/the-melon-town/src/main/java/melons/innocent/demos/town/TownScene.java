package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import melons.innocent.building.scene.BuildingInScene;
import melons.innocent.building.scene.PartShape;
import melons.innocent.building.scenes.Doorways;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.demos.village.Built;
import melons.innocent.doors.swing.Design.Solid;
import melons.innocent.doors.swing.Fittings;
import melons.innocent.doors.swing.Wood;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Melon town as a scene: every building and every road a thing of it, standing in the world itself. The buildings
 * of one design share one umbrella object, with a door hung in each doorway; a road is the parts it is built of.
 * All that a figure is told of the town, what bars it, what bears it, what is at hand, comes of this.
 *
 * @param town    the town
 * @param designs each of its buildings' designs as an umbrella object
 */
record TownScene(Town town, List<Umbrella> designs) {

    /** How far over the ground all that is built is set down, as it is drawn. */
    private static final double LIFT = 2;

    TownScene(final Town town) {
        // each by itself, so as many at once as there are processors
        this(town, town.designs().parallelStream().map(design -> new BuildingInScene(design.structure(), new Doorways(
                design.thing(), new Solid(new Wood.Varnished(), Fittings.STEEL, 0, 0), design.structure()))
                .umbrella()).toList());
    }

    /** How {@code block} stands in the world. */
    Frame stands(final Housing.Block block) {
        return stands(block.built());
    }

    private Frame stands(final Built built) {
        return new Frame(new Spot(built.stands().x(), built.stands().y() + LIFT, built.stands().z()), built.turned());
    }

    /** The whole town, every door shut. */
    Scene scene() {
        final Changes changes = new Scene().changes();
        town.housing().forEach(block -> changes.rooted(block.name(), designs.get(block.design()),
                stands(block)));
        // the same street is laid again and again, and is one umbrella object
        final Map<Structure, Umbrella> laid = new IdentityHashMap<>();
        town.roads().ways().forEach(way -> changes.rooted(way.name(), laid.computeIfAbsent(way.built().structure(),
                this::laid), stands(way.built())));
        town.paving().forEach(one -> changes.rooted(one.name(), laid(one.built().structure()),
                stands(one.built())));
        return changes.scene();
    }

    /**
     * A road, or whatever else the ground is laid with, as the parts it is built of, each by its own shape, numbered
     * where there are several of a name.
     */
    private Umbrella laid(final Structure built) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final Map<String, Integer> numbers = new TreeMap<>();
        built.parts().forEach(part -> parts.put(part.solid().name() + " " + numbers.merge(part.solid().name(), 1,
                Integer::sum), new Umbrella.Fitted(new Frame(), new PartShape(part.solid()).umbrella())));
        return new Made(parts);
    }
}
