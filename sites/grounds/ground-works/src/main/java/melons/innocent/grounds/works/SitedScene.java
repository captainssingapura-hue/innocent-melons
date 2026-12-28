package melons.innocent.grounds.works;

import melons.innocent.core.attributes.Kind;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Covers;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Clad;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.towers.walk.Stand;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Buildings sited on a land, as one scene.
 *
 * @param sited     them
 * @param stands    the buildings of each kind as they stand
 * @param furniture what stands on the land and is no building
 * @param furnished that, as it stands; nothing, where there is none
 */
record SitedScene(Sited sited, Map<Kind, Stand> stands, Furniture furniture, Optional<Stand> furnished) {

    /**
     * The land, and each groundwork and each building at the top level beside it, where it stands in the world: what
     * is stacked is attached to nothing, and is found by the index of all that stands at the top level. What is
     * within a building, or carried, is attached still.
     */
    Scene scene() {
        sited.stands().forEach(stand -> stand.fits(stand.moves()));
        Changes changes = sited.land().scene().changes();
        for (final Sited.Plot plot : sited.plots()) {
            final Frame at = plot.site().frame();
            final Umbrella building = stands.get(plot.kind()).umbrella(plot.stood());
            if (plot.filled().isPresent()) {
                changes = changes.rooted(plot.work(), umbrella(plot), at).rooted(plot.name(), building, at);
            } else {
                changes = changes.rooted(plot.name(), building, at);
            }
        }
        final Changes made = changes;
        final Changes let = sited.tenants().map(them -> them.into(made)).orElse(made);
        return furnished.map(stand -> furniture.into(let, stand)).orElse(let).scene();
    }

    private Umbrella umbrella(final Sited.Plot plot) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Bounds> solids = sited.solid(plot);
        for (int solid = 0; solid < solids.size(); solid++) {
            parts.put("anchor " + (solid + 1), new Umbrella.Fitted(new Frame(), new Plain(solids.get(solid))));
        }
        final Covers covers = new Covers(sited.faces(plot));
        return new Clad(new Made(parts), spot -> covers.at(spot).map(Cover::material));
    }
}
