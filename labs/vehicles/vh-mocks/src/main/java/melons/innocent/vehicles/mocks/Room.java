package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Sheet;

/**
 * The room one box of a sheet gives whatever is drawn there, in centimetres.
 *
 * @param middle how far to the right its middle is
 * @param half   how far it reaches to either side of that
 * @param low    how high its foot is
 * @param high   how high its top is
 * @param back   how far ahead its hind end is
 * @param front  how far ahead its front end is
 */
record Room(double middle, double half, double low, double high, double back, double front) {

    /** That of the box {@code sheet} calls {@code name}; refused, where it has none. */
    Room(final Sheet sheet, final String name) {
        this(sheet.blocks().stream().filter(block -> block.name().equals(name)).findFirst().map(Block::bounds)
                .orElseThrow(() -> new IllegalArgumentException("the sheet has no box called " + name)));
    }

    private Room(final Bounds box) {
        this(box.middle().across(), (box.most().across() - box.least().across()) / 2, box.least().up(), box.most()
                .up(), box.least().along(), box.most().along());
    }

    /** How high it is, from its foot to its top. */
    double tall() {
        return high - low;
    }

    /** So much of the way from its foot to its top. */
    double up(final double share) {
        return low + share * tall();
    }

    /** So much of the way from its hind end to its front. */
    double along(final double share) {
        return back + share * (front - back);
    }

    /** What is so far to the right of its middle, so high and so far ahead. */
    Vec3 at(final double across, final double up, final double along) {
        return new Vec3(middle + across, up, along);
    }
}
