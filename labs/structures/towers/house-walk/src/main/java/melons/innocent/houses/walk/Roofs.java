package melons.innocent.houses.walk;

import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.scene.Frame;
import melons.innocent.houses.core.Enclosure;
import melons.innocent.houses.core.House;
import melons.innocent.houses.core.Part;
import melons.innocent.houses.core.Tiled;
import melons.innocent.towers.core.Attached;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * How the houses of a stand are roofed, by the name of each in the scene: for whoever draws tiles. A house whose roof
 * is not covered has none here.
 */
public record Roofs(Stand stand, House house) {

    /**
     * One house's roof.
     *
     * @param house  the house's name in the scene
     * @param tiles  how it is tiled
     * @param stands where the house stands for good, where nothing will ever move it; else it is asked of the scene
     */
    public record Roof(String house, Tiled tiles, Optional<Frame> stands) {

        /** Of a house that is wherever the scene has it. */
        public Roof(final String house, final Tiled tiles) {
            this(house, tiles, Optional.empty());
        }
    }

    public List<Roof> all() {
        final Enclosure roof = new Enclosure(house, Part.ROOF);
        final List<Roof> all = new ArrayList<>();
        for (final Matrix.Stood one : stand.matrix().stood()) {
            final Id id = one.existence().id();
            for (final Attached attached : stand.resolved().value(new Ask(id, house.attached()), Attachments.class)
                    .orElseThrow().all()) {
                if (attached.kind().equals(roof.kind())) {
                    all.add(new Roof(stand.name(one), stand.resolved().value(new Ask(roof.id(id, attached.name()),
                            roof.tiles()), Tiled.class).orElseThrow()));
                }
            }
        }
        return all;
    }
}
