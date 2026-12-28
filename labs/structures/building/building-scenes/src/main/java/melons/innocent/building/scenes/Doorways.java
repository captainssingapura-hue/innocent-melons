package melons.innocent.building.scenes;

import com.example.fxsuite.avatar.build.Solid;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.taxonomy.Concrete;
import melons.innocent.building.scene.PartShape;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.doors.swing.Design;

import java.util.Optional;
import java.util.function.Function;

/**
 * What is hung in the doorways of a building of some kind, each door's front to whoever comes to it: outward, but for a
 * point block's flats, whose doors are round the lobby within it, and a slab block's corner flats, whose doors are
 * across the ends of its corridor. A board no door is made for, too wide or too high, as a city gate's leaf that stands
 * open, is left as it was built.
 *
 * @param thing  what kind of building it is
 * @param design how its doors are designed
 * @param middle the middle of it
 */
public record Doorways(Concrete thing, Design design, Spot middle)
        implements Function<Solid, Optional<Umbrella.Fitted>> {

    /** The doorways of {@code built}. */
    public Doorways(final Concrete thing, final Design design, final Structure built) {
        this(thing, design, built.solids().stream().flatMap(solid -> solid.corners().stream())
                .map(corner -> new Spot(corner.across(), corner.up(), corner.along()))
                .map(corner -> new Bounds(corner, corner)).reduce(Bounds::and).orElseThrow().middle());
    }

    private boolean out(final Solid board) {
        return !(thing instanceof Buildings.PointBlock)
                && !(thing instanceof Buildings.SlabBlock && board.name().startsWith("corner"));
    }

    @Override
    public Optional<Umbrella.Fitted> apply(final Solid board) {
        return new HungDoors(design, middle, out(board)).apply(board)
                .or(() -> Optional.of(new Umbrella.Fitted(new Frame(), new PartShape(board).umbrella())));
    }
}
