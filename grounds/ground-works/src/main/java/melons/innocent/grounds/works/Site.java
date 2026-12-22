package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxed;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.grounds.core.Facing;

/**
 * Where a building stands on a land, in the land's frame: the middle of its footprint across and along, how high its
 * foot is, and which way it faces. The foot is level whatever the land does under it; what lies between the two is the
 * groundwork's. The building and its groundwork are both said in the building's own frame, and both turn with it.
 *
 * @param across where the middle of its footprint is
 * @param along  where the middle of its footprint is
 * @param foot   how high its foot is
 * @param facing which way its front faces on the land
 */
public record Site(double across, double along, double foot, Facing facing) implements Scalar {

    /** Facing as it was made. */
    public Site(final double across, final double along, final double foot) {
        this(across, along, foot, new Facing());
    }

    /** A spot of the building's own frame, so far across and along from its middle, where it is on the land. */
    public Spot onLand(final double x, final double z) {
        final Spot turned = facing.outward(new Spot(x, 0, z));
        return new Spot(across + turned.across(), foot, along + turned.along());
    }

    /** How the building's own frame lies in the land's: its foot's middle, turned as it faces. */
    public Frame frame() {
        return new Frame(new Spot(across, foot, along), facing.turn());
    }

    /** The upright box on the land round a box of the building's own frame. */
    public Bounds round(final Bounds own) {
        return frame().outward(own);
    }

    /** A solid box of the building's own frame, as it is on the land: turned as the building is. */
    public Plain onLand(final Bounds own) {
        final Frame frame = frame();
        final Boxed box = new Boxed(own);
        return new Plain(frame.outward(own), spot -> {
            final Form.Off off = box.off(frame.inward(spot));
            return new Form.Off(off.far(), frame.turned().turned(off.out()));
        });
    }
}
