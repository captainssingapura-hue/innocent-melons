package melons.innocent.testkit.playground;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.Slab;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Strip;
import melons.innocent.core.subworld.Topside;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;

/**
 * One thing of a lane, said once for all that ask of it: the boxes it is in the way as, the surface there is on it,
 * and the thing of the core's world it is. Each is a thing of its own, with a name, so a lane's surface is carried on
 * from one provider to the next.
 */
public sealed interface Piece {

    /** What it is called, as no other thing is. */
    String name();

    /** What kind of sub-world it is. */
    Leaf<?> kind();

    /** The boxes it is in the way as. */
    List<Bounds> parts();

    /** What there is to walk on of it. */
    Walkable surface();

    /** It as a thing of the core's world, fixed in place, and where it stands. */
    Rigid rigid();

    Placed placed();

    /**
     * A box standing square: a kerb, a tread, a roof.
     *
     * @param name what it is called
     * @param box  where it is
     */
    record Block(String name, Bounds box) implements Piece {

        /** How heavy it is, in kilograms a cubic metre: concrete's, though nothing here moves. */
        private static final double DENSE = 2_400;

        @Override
        public Leaf<?> kind() {
            return new SubWorlds.GenericBuilding();
        }

        @Override
        public List<Bounds> parts() {
            return List.of(box);
        }

        @Override
        public Walkable surface() {
            return new Topside(name, kind(), new Pieces(parts()), 1);
        }

        @Override
        public Rigid rigid() {
            final Spot size = box.most().minus(box.least());
            return new Rigid(name, new Box(size.across(), size.up(), size.along()), DENSE).anchored();
        }

        @Override
        public Placed placed() {
            return new Placed(box.middle());
        }
    }

    /**
     * A slab leaning along its lane. Its surface is the slope it is. It is in the way as a road works' deck is, flat
     * boxes each with its top as high as the slope is at the box's upper end, so a box stands over the slope by up
     * to what a deck's does.
     *
     * @param name what it is called
     * @param from the middle of its top where the lane comes onto it
     * @param to   the middle of its top where the lane leaves it, further along
     * @param half how far it reaches to each side
     */
    record Ramp(String name, Spot from, Spot to, double half) implements Piece {

        /** How heavy it is, in kilograms a cubic metre: concrete's, though nothing here moves. */
        private static final double DENSE = 2_400;

        /** How much each of the boxes it is in the way as rises, at most, and how thick it is. */
        private static final double RISES = 15;
        private static final double THICK = 20;

        @Override
        public Leaf<?> kind() {
            return new SubWorlds.GenericElevatedRoad();
        }

        @Override
        public List<Bounds> parts() {
            final int count = Math.max(1, (int) Math.ceil(Math.abs(to.up() - from.up()) / RISES));
            final List<Bounds> parts = new ArrayList<>();
            for (int part = 0; part < count; part++) {
                final Spot near = from.plus(to.minus(from).times((double) part / count));
                final Spot far = from.plus(to.minus(from).times((part + 1.0) / count));
                parts.add(new Bounds(new Spot(from.across() - half, Math.min(near.up(), far.up()) - THICK,
                        near.along()), new Spot(from.across() + half, Math.max(near.up(), far.up()), far.along())));
            }
            return parts;
        }

        @Override
        public Walkable surface() {
            return new Strip(name, kind(), from, to, half, 0, 1);
        }

        /** How long its top is, along its slope. */
        private double length() {
            return to.minus(from).length();
        }

        @Override
        public Rigid rigid() {
            return new Rigid(name, new Slab(2 * half, THICK, length()), DENSE).anchored();
        }

        @Override
        public Placed placed() {
            final Turn leans = new Turn(new Spot(1, 0, 0),
                    -Math.atan2(to.up() - from.up(), to.along() - from.along()));
            return new Placed(from.minus(leans.turned(new Spot(0, THICK / 2, -length() / 2))), leans);
        }
    }
}
