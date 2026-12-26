package melons.innocent.ropeways.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.core.Facing;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.ropeways.machine.Lift;
import melons.innocent.ropeways.scene.RopewayInScene;
import melons.innocent.ropeways.station.Hall;
import melons.innocent.ropeways.station.Station;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A ropeway's two stations as buildings to be sited: the hall at each end, sized by the lift, its floor at the level
 * of its wheel's ground, facing as its line leaves. Sited, each has its groundwork, which levels its ground, digs its
 * bay and carries its posts down, before anything of it is built. The lower station holds the drive.
 *
 * @param in the ropeway
 */
public record Halls(RopewayInScene in) {

    private static final double WALK = 300;
    private static final double DEEP = 100;
    private static final double LOOKED = 250;
    /** How far beyond its feet a station's piers are grown. */
    private static final double GROWN = 20;

    private Hall plain(final boolean lower) {
        final Lift lift = in.ropeway().lift();
        return new Hall(lift.gauge(), lift.station(), lift.rope(), lift.carrier().reaches(), WALK, DEEP, 0, lower);
    }

    /** Where a station's own frame lies: the middle of its plan at its wheel's ground, its line leaving ahead. */
    public Frame frame(final boolean lower) {
        final Frame hub = in.station(lower);
        return new Frame(hub.outward(new Spot(0, 0, -plain(lower).hub())), hub.turned());
    }

    /** A station's sizes, its sides going down as far as the land under it is lower than its floor. */
    public Hall hall(final boolean lower) {
        final Hall plain = plain(lower);
        final Frame frame = frame(lower);
        final double level = frame.at().up();
        double lowest = level;
        for (double across = -plain.half(); across <= plain.half(); across += LOOKED) {
            for (double along = -plain.length() / 2; along <= plain.length() / 2; along += LOOKED) {
                final Spot there = frame.outward(new Spot(across, 0, along));
                lowest = Math.min(lowest, in.ropeway().land().applyAsDouble(there.across(), there.along()));
            }
        }
        return plain.under(level - lowest);
    }

    /** What a station is called. */
    public String named(final boolean lower) {
        return in.named() + (lower ? ", lower station" : ", upper station");
    }

    /** The kind of building a station is. */
    public Station kind(final boolean lower) {
        return new Station(lower);
    }

    /** A station as it is asked to be sited: on piers, at its wheel's ground, facing as its line leaves. */
    public Sited.Asked asked(final boolean lower) {
        final Frame frame = frame(lower);
        final Spot ahead = frame.outward(new Spot(0, 0, 1)).minus(frame.at());
        final double long1 = Math.hypot(ahead.across(), ahead.along());
        return new Sited.Asked(kind(lower).one(named(lower), hall(lower)), lower ? "a lift's drive station"
                : "a lift's return station", frame.at().across(), frame.at().along(), Optional.of(
                        new Filled.Pillars(GROWN)), OptionalDouble.of(frame.at().up()), new Facing(ahead.across()
                                / long1, ahead.along() / long1));
    }

    /** Both, the lower first. */
    public List<Sited.Asked> asked() {
        return List.of(asked(true), asked(false));
    }
}
