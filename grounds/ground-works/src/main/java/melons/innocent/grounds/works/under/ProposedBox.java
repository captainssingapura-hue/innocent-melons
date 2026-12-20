package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Proposes a box tunnel for something in a land, to be written down: the land dug away beside its walls just as far out
 * as it needs to be, from the top of the earth on it; and windows in the wall that has less of the land beside it,
 * where a ledge under them comes out of the land before long. It is a proposal; the specification is what is written,
 * and nobody asks this again.
 *
 * @param name     what it is to be called
 * @param supports what it is to support
 * @param under    the underside of each of those, in centimetres and over the sea
 * @param land     the land as it lies
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 */
public record ProposedBox(String name, List<Part> supports, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** Its room, over a road 20 cm over its surface; its concrete; and the earth on it. */
    private static final double HIGH = 5.7;
    private static final BoxTunnel.Concrete CONCRETE = new BoxTunnel.Concrete(0.5, 0.6, 0.5, 0.6);
    private static final double COVER = 1;
    /** A window: how wide, how far from the next, from just over a barrier to how high; and how far from an end. */
    private static final double WIDE = 3;
    private static final double APART = 1;
    private static final double SILL = 1.3;
    private static final double HEAD = 4.3;
    private static final double IN = 1.5;
    /** The ledge under windows: how far under them, and how far out it may go; it falls toward the wall a little. */
    private static final double LEDGE = 0.2;
    private static final List<Tried.Lean> LEVEL = List.of(new Tried.Lean(0.02, 14));
    /** How steep the land is dug away elsewhere, gentle before steep; and how far past the land that goes. */
    private static final List<Tried.Lean> LEANS = List.of(new Tried.Lean(1, 15), new Tried.Lean(2, 15), new Tried
            .Lean(4, 20));
    private static final double PAST = 30;
    private static final double TOLD = 5;

    public BoxTunnel found() {
        final double top = HIGH + CONCRETE.roof() + COVER;
        final BoxTunnel.Beside any = new BoxTunnel.Beside(top, List.of(new BoxTunnel.Slope(0, 1, 1)));
        final Strip bed = new Bed(box(Optional.empty(), any, any), under).strip();
        final boolean right = beside(bed, true) < beside(bed, false);
        final BoxTunnel.Beside other = settled(bed, !right, top, LEANS).orElseThrow(() -> new IllegalStateException(
                "however steep, the land beside " + name + " cannot be dug away"));
        final Optional<BoxTunnel.Windows> windows = windows(bed, right);
        final Optional<BoxTunnel.Beside> ledge = windows.flatMap(some -> settled(bed, right, SILL - LEDGE, LEVEL));
        final BoxTunnel.Beside lower = ledge.or(() -> settled(bed, right, top, LEANS)).orElseThrow();
        return box(ledge.isPresent() ? windows : Optional.empty(), right ? other : lower, right ? lower : other);
    }

    private BoxTunnel box(final Optional<BoxTunnel.Windows> windows, final BoxTunnel.Beside left,
                          final BoxTunnel.Beside right) {
        return new BoxTunnel(name, supports, HIGH, CONCRETE, new BoxTunnel.Cover(COVER, covered()), windows, left,
                right);
    }

    /** What covers the land there, where it is level. */
    private Ground covered() {
        final Spot middle = under.getFirst().left().get(under.getFirst().left().size() / 2);
        return land.cover(land.made(middle.across(), middle.along()), 1);
    }

    /** As many windows as there is room for, in the middle of it. */
    private Optional<BoxTunnel.Windows> windows(final Strip bed, final boolean right) {
        final double length = bed.along().getLast() / METRE;
        final int many = (int) Math.floor((length - 2 * IN + APART) / (WIDE + APART));
        if (many < 1) {
            return Optional.empty();
        }
        final double from = Math.rint((length - many * (WIDE + APART) + APART) / 2 * METRE) / METRE;
        return Optional.of(new BoxTunnel.Windows(right, from, many, WIDE, APART, SILL, HEAD));
    }

    /** How high the land beside a wall is, on the whole. */
    private double beside(final Strip bed, final boolean right) {
        return bed.sideways(3 * METRE).round().stream().skip(right ? bed.left().size() : 0).limit(bed.left().size())
                .mapToDouble(spot -> -new Rim(land, datum).over(spot)).average().orElseThrow();
    }

    /** The land dug away beside a wall until it is out of it everywhere; none, where it cannot be. */
    private Optional<BoxTunnel.Beside> settled(final Strip bed, final boolean right, final double high,
                                               final List<Tried.Lean> leans) {
        final List<Double> along = bed.along();
        final int many = (int) Math.max(1, Math.ceil(along.getLast() / METRE / TOLD)) + 1;
        final double every = along.getLast() / METRE / (many - 1);
        final Tried tried = new Tried(leans, many);
        while (true) {
            final List<BoxTunnel.Slope> slopes = new ArrayList<>();
            for (int k = 0; k < many; k++) {
                final Sides.Side side = tried.at(0, k);
                slopes.add(new BoxTunnel.Slope(Math.rint(every * k * 10) / 10, side.steep(), side.out()));
            }
            final BoxTunnel.Beside said = new BoxTunnel.Beside(high, slopes);
            final Formed formed = new BuiltBox(box(Optional.empty(), said, said), bed).beside(right);
            final boolean[][] more = new boolean[2][many];
            for (int k = 0; k + 1 < along.size(); k++) {
                if (new FittedBox.Out(land, datum).clear(formed, right, k) < PAST) {
                    final int before = (int) Math.min(many - 1, along.get(k) / METRE / every);
                    more[0][before] = true;
                    more[0][Math.min(many - 1, before + 1)] = true;
                }
            }
            try {
                if (!tried.further(more)) {
                    return Optional.of(said);
                }
            } catch (final IllegalStateException none) {
                return Optional.empty();
            }
        }
    }
}
