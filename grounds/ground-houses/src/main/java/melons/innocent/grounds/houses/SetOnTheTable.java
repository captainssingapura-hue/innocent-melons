package melons.innocent.grounds.houses;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.walk.OnTheRide;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.walk.Stand;

import java.util.List;

/** One building of a stand set on the turntable, its ground floor's slab on the table's top. */
record SetOnTheTable(Stand stand, Matrix.Stood one) {

    /** How far out the turntable reaches beyond the building's farthest corner, for room to stand round it. */
    private static final double ROOM = 270;

    OnTheRide ride() {
        final Umbrella building = stand.umbrella(one);
        final Bounds round = building.bounds();
        final double reach = Math.hypot(Math.max(-round.least().across(), round.most().across()),
                Math.max(-round.least().along(), round.most().along()));
        return new OnTheRide(reach + ROOM, (changes, table, top) -> changes.set(stand.name(one), building, table,
                new Frame(new Spot(0, top - round.least().up(), 0))), List.of(new OnTheRide.Shown(new Path(stand.name(
                        one)), stand.faces(one))), one.said() + ", set on the table");
    }
}
