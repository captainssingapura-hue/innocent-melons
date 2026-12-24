package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/**
 * A square of a land, 250 m each way, as its trees are taken together: known by the land and by which it is across and
 * along, counted from the land's middle, and nothing more. What stands in it is worked out from that when it is asked,
 * for that ground alone, and is the same every time.
 */
record WoodCell(Relief land, int column, int row) {

    /** How far each is across, and along, in centimetres. */
    static final double SIZE = 25_000;

    /**
     * Its least corner. Cells are counted from the land's middle, or, on a land an odd number of them wide, from half a
     * cell aside of it, so that none is half on the land.
     */
    double across() {
        return column * SIZE - aside(land.side());
    }

    double along() {
        return row * SIZE - aside(land.deep());
    }

    private double aside(final double reach) {
        return reach % (2 * SIZE) == SIZE ? SIZE / 2 : 0;
    }

    /** The cell of {@code land} a spot is in. */
    WoodCell(final Relief land, final Spot spot) {
        this(land, new WoodCell(land, 0, 0), spot);
    }

    private WoodCell(final Relief land, final WoodCell first, final Spot spot) {
        this(land, (int) Math.floor((spot.across() - first.across()) / SIZE), (int) Math.floor((spot.along() - first
                .along()) / SIZE));
    }

    /** Where its least corner is, at the level heights are counted from. */
    Vec3 corner() {
        return new Vec3(across(), 0, along());
    }

    double middle() {
        return across() + SIZE / 2;
    }

    double beyond() {
        return along() + SIZE / 2;
    }

    /** The trees whose feet are in it, or within {@code reach} of it, across or along. */
    List<Grown> trees(final double reach) {
        return land.heights().map(heights -> heights.grown(middle(), beyond(), SIZE / 2 + reach, land::high)).orElse(
                List.of()).stream().filter(one -> one.sort().tree()).toList();
    }
}
