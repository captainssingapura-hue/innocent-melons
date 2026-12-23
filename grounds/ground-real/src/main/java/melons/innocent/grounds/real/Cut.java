package melons.innocent.grounds.real;

import melons.innocent.grounds.core.CutOut;

import java.util.List;

/**
 * An oblong cut out of a real place, as a value: the place it is cut from, how far east and north of that place's
 * middle its own middle is, and how wide and deep it is, all in metres. Its land is the place's own there, measured,
 * covered, watered, grown and lived in exactly as it is in the place, since everything of a place is worked out from
 * where it is in it. A smaller one may be cut out of it, and is cut out of the same place.
 *
 * @param of    the place
 * @param name  what the piece is called
 * @param east  how far east of the place's middle its middle is
 * @param north how far north
 * @param wide  how far it reaches east to west, all told
 * @param deep  how far north to south
 */
public record Cut(Place of, String name, double east, double north, double wide, double deep) {

    public Cut {
        if (Math.abs(east) + wide / 2 > of.wide() / 2 || Math.abs(north) + deep / 2 > of.deep() / 2) {
            throw new IllegalArgumentException(name + " reaches beyond " + of.name());
        }
    }

    /** One cut out of this one, its middle so far east and north of this one's. */
    public Cut cut(final String called, final double further, final double beyond, final double across,
                   final double along) {
        return new Cut(of, called, east + further, north + beyond, across, along);
    }

    /** The piece as a place of its own. */
    public Place place() {
        return new Place(name, of.north(north), of.east(east), wide, deep, of.covering());
    }

    /** Its land, so many halvings finer than its points unless {@code -Dland.fine=} says; no bed of a lake is known. */
    public RealLand land(final int usual) {
        final RealLand whole = new RealLand(of, List.of(), usual);
        return new RealLand(place(), whole.heights(), new CutOut(whole.shape(), 100 * east, 100 * north, 100 * wide,
                100 * deep), List.of());
    }
}
