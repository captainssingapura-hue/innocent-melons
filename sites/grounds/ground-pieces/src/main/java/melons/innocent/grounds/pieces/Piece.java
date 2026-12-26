package melons.innocent.grounds.pieces;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.real.Cut;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.towers.core.Tower;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * One square of real land by itself, with nothing drawn round it: where it is cut from, how large it is and what is on
 * it. The same choices are always the same piece. It is a map like any other ({@link #walk}): walked, flown over, its
 * trees and houses in the way, a wall nobody sees at its edge.
 *
 * @param of     where it is cut from
 * @param metres how large it is, each way: a kilometre, or that halved once or twice
 * @param has    what is on its ground
 */
public record Piece(Cutting of, int metres, Set<Has> has) {

    /** How large a piece may be, the smallest first: whole numbers of the cells a wood is baked in. */
    private static final int LARGEST = 1_000;
    private static final int USUAL = 500;
    /** How many halvings finer than its points a land a kilometre each way is made near the eye, as every map is. */
    private static final int FINE = 5;

    public Piece {
        has = has.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(has));
        if (metres != LARGEST && metres != LARGEST / 2 && metres != LARGEST / 4) {
            throw new IllegalArgumentException("a piece is " + LARGEST + " m each way, or half that, or a quarter, and"
                    + " not " + metres);
        }
    }

    /** One of the usual size with everything the land has on it. */
    public Piece(final Cutting of) {
        this(of, USUAL, EnumSet.allOf(Has.class));
    }

    /** The sizes a piece may be, in metres each way. */
    public List<Integer> sizes() {
        return List.of(LARGEST / 4, LARGEST / 2, LARGEST);
    }

    /** It as the map it is walked as. No card is asked, so it may be worked out on any thread. */
    public BaseWalk walk() {
        return walk(of.cut(metres), OptionalDouble.empty());
    }

    /**
     * Where the piece beside it is cut from that is so many pieces further across and along, as large as it is and
     * right against it or against another that is; nothing, where the land it is cut from does not reach so far.
     */
    Optional<Cut> beside(final int across, final int along) {
        final Cut own = of.cut(metres);
        final double east = own.east() + (double) across * metres;
        final double north = own.north() + (double) along * metres;
        final double half = metres / 2.0;
        return Math.abs(east) + half > own.of().wide() / 2 || Math.abs(north) + half > own.of().deep() / 2 ? Optional
                .empty() : Optional.of(own.cut(own.name(), (double) across * metres, (double) along * metres, metres,
                        metres));
    }

    /** How high the foot of a piece cut from {@code cut} is of itself, in centimetres over the land's base. */
    double foot(final Cut cut) {
        return new Alone(cut.land(fine()).shape(), has, metres).at();
    }

    private int fine() {
        // a smaller piece is a smaller tile with as many points: so many halvings fewer come to the same fineness
        return FINE - Integer.numberOfTrailingZeros(LARGEST / metres);
    }

    /** One cut from {@code cut} with the same on it, its foot at {@code foot} where that is said. */
    BaseWalk walk(final Cut cut, final OptionalDouble foot) {
        final RealLand land = cut.land(fine());
        final List<Village> lived = has.contains(Has.HOUSES) ? List.of(new Village(land.relief(), List.of())) : List
                .of();
        final Heights shape = lived.isEmpty() ? land.shape() : lived.getFirst().cleared(land.shape());
        final Alone block = foot.isPresent() ? new Alone(shape, has, foot.getAsDouble()) : new Alone(shape, has,
                metres);
        final RealLand alone = new RealLand(land.place(), land.heights(), block, land.lakes());
        final Base base = new Mapped(alone).base(said(), List.of(new Tower()), List.of(), String.format(Locale.ROOT,
                "0,%.0f,0,1", 20 - metres / 2.0));
        return new BaseWalk(base, List.copyOf(lived));
    }

    /** What it is, in a few words. */
    public String said() {
        return of.said() + ", " + metres + " m each way";
    }
}
