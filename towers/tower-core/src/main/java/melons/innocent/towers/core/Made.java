package melons.innocent.towers.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/** Pieces of a tower, each a box of some material. */
record Made() {

    Panel concrete(final Bounds box) {
        return new Panel(box, new Cover(new Materials.Concrete()));
    }

    Panel steel(final Bounds box) {
        return new Panel(box, new Cover(new Materials.BrushedSteel()));
    }

    Panel bronze(final Bounds box) {
        return new Panel(box, new Cover(new Materials.Bronze()));
    }

    Panel brick(final Bounds box) {
        return new Panel(box, new Cover(new Materials.CommonRedBrick()));
    }

    Panel glass(final Bounds box) {
        return new Panel(box, new Cover(new Materials.Glass(), 1, 1, 1, true));
    }

    Panel coated(final Bounds box) {
        return new Panel(box, new Cover(new Materials.CoatedGlass(), 1, 1, 1, true));
    }

    Panel painted(final Bounds box, final double red, final double green, final double blue) {
        return new Panel(box, new Cover(new Materials.GlossPaint(), red, green, blue, false));
    }

    /** The box from so far across, up and along to so far. */
    Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0, final double z1) {
        return new Bounds(new Spot(Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)),
                new Spot(Math.max(x0, x1), Math.max(y0, y1), Math.max(z0, z1)));
    }
}
