package melons.innocent.testkit.playground;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Topside;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;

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

    /** What it is made of. */
    Made made();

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
     * @param made what it is made of
     */
    record Block(String name, Bounds box, Made made) implements Piece {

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
     * A solid laid along a line: a ramp, a deck, a parapet that climbs with them, a spiral. Its surface is its top as
     * its line has it, and it is in the way as the boxes it is cut into, which stand a little over that.
     *
     * @param name what it is called
     * @param laid the solid, which says itself where it is
     * @param made what it is made of
     */
    record Along(String name, Laid laid, Made made) implements Piece {

        /** How heavy it is, in kilograms a cubic metre: concrete's, though nothing here moves. */
        private static final double DENSE = 2_400;

        @Override
        public Leaf<?> kind() {
            return new SubWorlds.GenericElevatedRoad();
        }

        @Override
        public List<Bounds> parts() {
            return new Cut(laid).boxes();
        }

        @Override
        public Walkable surface() {
            return new Lying(name, kind(), laid);
        }

        @Override
        public Rigid rigid() {
            return new Rigid(name, laid, DENSE).anchored();
        }

        @Override
        public Placed placed() {
            return new Placed(new Spot(0, 0, 0));
        }
    }
}
