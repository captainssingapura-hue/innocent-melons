package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A hollow in the land under a level, as the bed of a lake: an oval round its middle, deepest there and rising to the
 * level at its rim, ever less steeply the nearer the middle; and beyond its rim a bank, rising twice as steeply as it
 * goes out, as a cirque's wall may, which is cut back to wherever the land is lower. It is the bed alone; whatever
 * fills it is another thing's. In centimetres, its heights from the land's height of nothing.
 *
 * @param across  where its middle is, east of the land's
 * @param along   and north
 * @param length  how long it is from end to end
 * @param width   how wide it is across that
 * @param way     which way its length lies, in degrees from north
 * @param rim     how high its rim is
 * @param deepest how far under that its middle is
 */
public record Bowl(double across, double along, double length, double width, double way, double rim, double deepest)
        implements Scalar {

    /** How many corners each ring of it has, and how many rings there are from its middle out. */
    private static final int SIDES = 32;
    private static final int RINGS = 8;
    /** How far out its bank goes, and how far up: where the land is higher still, the land is left as it is. */
    private static final double OUT = 4_000;
    private static final double UP = 8_000;

    public Bowl {
        if (!(length > 0) || !(width > 0) || !(deepest > 0)) {
            throw new IllegalArgumentException("a bowl takes up some room and goes down some way: " + length + " by "
                    + width + ", " + deepest + " deep");
        }
    }

    /** It as what is dug: a flat piece between each two corners of each two rings. */
    public Dug dug() {
        final List<Flat> flats = new ArrayList<>();
        final Spot middle = new Spot(across, rim - deepest, along);
        for (int side = 0; side < SIDES; side++) {
            flats.add(new Flat(List.of(middle, at(1, side), at(1, side + 1))));
        }
        for (int ring = 1; ring < RINGS; ring++) {
            for (int side = 0; side < SIDES; side++) {
                flats.add(new Flat(List.of(at(ring, side), at(ring + 1, side), at(ring + 1, side + 1))));
                flats.add(new Flat(List.of(at(ring, side), at(ring + 1, side + 1), at(ring, side + 1))));
            }
        }
        for (int side = 0; side < SIDES; side++) {
            flats.add(new Flat(List.of(at(RINGS, side), bank(side), bank(side + 1))));
            flats.add(new Flat(List.of(at(RINGS, side), bank(side + 1), at(RINGS, side + 1))));
        }
        return new Trench(flats);
    }

    /** A corner of the top of its bank, out from its rim the way its middle is not. */
    private Spot bank(final int side) {
        final Spot rim = at(RINGS, side);
        final Spot out = rim.minus(new Spot(across, rim.up(), along));
        final Spot more = out.times(OUT / out.length());
        return new Spot(rim.across() + more.across(), rim.up() + UP, rim.along() + more.along());
    }

    /** A corner of one of its rings, the rings counted from its middle out. */
    private Spot at(final int ring, final int side) {
        final double share = (double) ring / RINGS;
        final double turned = 2 * StrictMath.PI * side / SIDES;
        final double out = share * length / 2 * StrictMath.cos(turned);
        final double aside = share * width / 2 * StrictMath.sin(turned);
        final double to = StrictMath.toRadians(way);
        return new Spot(across + out * StrictMath.sin(to) + aside * StrictMath.cos(to), rim - deepest * (1 - share
                * share), along + out * StrictMath.cos(to) - aside * StrictMath.sin(to));
    }
}
