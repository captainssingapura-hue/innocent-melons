package melons.innocent.ropeways.walk;

import melons.innocent.core.attributes.Existence;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Facing;
import melons.innocent.grounds.core.Pad;
import melons.innocent.ropeways.machine.Lift;
import melons.innocent.ropeways.scene.RopewayInScene;
import melons.innocent.ropeways.station.Hall;
import melons.innocent.ropeways.station.Station;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.List;

/**
 * A ropeway's two stations: the hall at each end, sized by the lift, its plinth as deep as the land under it is
 * lower than its wheel's ground; and the level ground each wants, a pit cut in the land wherever that is higher, so
 * no carrier and no floor is in the hillside. The lower station holds the drive.
 *
 * @param in the ropeway
 */
public record Halls(RopewayInScene in) {

    private static final double WALK = 300;
    private static final double ROUND = 350;
    private static final double LOOKED = 250;

    /** A station's sizes, its plinth not yet reckoned. */
    private Hall plain(final boolean lower) {
        final Lift lift = in.ropeway().lift();
        return new Hall(lift.gauge(), lift.station(), lift.rope(), lift.raised(), lift.carrier().reaches(), WALK, 0,
                lower);
    }

    /** A station's sizes: the lower one's, or the upper's. */
    public Hall hall(final boolean lower) {
        final Hall plain = plain(lower);
        final Frame frame = in.station(lower);
        final double level = frame.at().up();
        double lowest = level;
        for (double across = -plain.half(); across <= plain.half(); across += LOOKED) {
            for (double along = -plain.back() - ROUND; along <= plain.reach(); along += LOOKED) {
                final Spot there = frame.outward(new Spot(across, 0, along));
                lowest = Math.min(lowest, in.ropeway().land().applyAsDouble(there.across(), there.along()));
            }
        }
        return plain.under(level - lowest);
    }

    /** The level ground a station wants, as a pit cut in the land at its wheel's ground. */
    public Dug pad(final boolean lower) {
        final Hall plain = plain(lower);
        final Frame frame = in.station(lower);
        final double middle = (plain.reach() - plain.back() - ROUND) / 2;
        final Spot at = frame.outward(new Spot(0, 0, middle));
        final Spot ahead = frame.outward(new Spot(0, 0, 1)).minus(frame.at());
        return new Pad(at.across(), at.along(), plain.half() + ROUND, (plain.reach() + plain.back() + ROUND) / 2
                + ROUND, frame.at().up(), 1.5, 2_500, new Facing(ahead.across(), ahead.along()));
    }

    /** Both pits. */
    public List<Dug> pads() {
        return List.of(pad(true), pad(false));
    }

    /** What a station is called in the scene. */
    public String named(final boolean lower) {
        return in.named() + (lower ? ", lower station" : ", upper station");
    }

    /** A station made and resolved, to be stood wherever its frame lies. */
    public Stand stand(final boolean lower) {
        final Station kind = new Station(lower);
        final Existence one = kind.one(named(lower), hall(lower));
        return new Stand(kind, new Matrix(new Tower(), List.of(new Matrix.Stood(one, "lift stations", named(lower), 0,
                0))));
    }
}
