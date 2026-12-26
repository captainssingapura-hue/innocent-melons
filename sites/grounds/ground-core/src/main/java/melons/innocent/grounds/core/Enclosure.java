package melons.innocent.grounds.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * What holds a box of made ground, as it is made: of concrete, a floor under the box and four walls round it, up to so
 * far over where the ground's height is nothing. Held by nothing, there is none of it and the box is as it was.
 */
record Enclosure(Bounds ground, Holding holding) {

    /** The box of the ground and of what holds it. */
    Bounds box() {
        return holding instanceof Holding.Enclosed held ? new Bounds(ground.least().minus(new Spot(held.wall(),
                held.floor(), held.wall())), new Spot(ground.most().across() + held.wall(), Math.max(
                ground.most().up(), held.rim()), ground.most().along() + held.wall())) : ground;
    }

    /** Its pieces: a floor, and a wall each side. */
    List<Panel> pieces() {
        if (!(holding instanceof Holding.Enclosed held)) {
            return List.of();
        }
        final Bounds out = box();
        final double top = Math.max(held.rim(), 0);
        final double foot = ground.least().up();
        return List.of(concrete(out.least().across(), out.most().across(), out.least().up(), foot, out.least().along(),
                        out.most().along()),
                concrete(out.least().across(), ground.least().across(), foot, top, out.least().along(),
                        out.most().along()),
                concrete(ground.most().across(), out.most().across(), foot, top, out.least().along(),
                        out.most().along()),
                concrete(ground.least().across(), ground.most().across(), foot, top, out.least().along(),
                        ground.least().along()),
                concrete(ground.least().across(), ground.most().across(), foot, top, ground.most().along(),
                        out.most().along()));
    }

    private Panel concrete(final double x0, final double x1, final double y0, final double y1, final double z0,
                           final double z1) {
        return new Panel(new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1)), new Cover(new Materials.Concrete()));
    }
}
