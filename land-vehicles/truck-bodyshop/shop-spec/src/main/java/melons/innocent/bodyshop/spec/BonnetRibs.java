package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * A bonnet's shape, shut, from its lines: ribs across it one after another from its back edge to its nose, as many
 * places on each.
 *
 * @param shell its shell's lines
 * @param wings its wings'
 */
public record BonnetRibs(BonnetLines shell, WingLines wings) {

    /** How far apart its ribs are, and near its nose, where it goes down. */
    private static final double APART = 5;
    private static final double CLOSE = 2;
    private static final double GOES_DOWN = 88;
    /** How many steps its sides are in, its corners and its top, to the middle. */
    private static final int SIDE = 5;
    private static final int CORNER = 8;
    private static final int TOP = 8;

    /** Where its ribs are, by where their middles are. */
    public List<Double> along() {
        final List<Double> all = new ArrayList<>();
        for (double at = BonnetLines.BACK; at < GOES_DOWN - 1; at += APART) {
            all.add(at);
        }
        for (double at = GOES_DOWN; at < BonnetLines.NOSE + 0.1; at += CLOSE) {
            all.add(at);
        }
        return all;
    }

    /** Where the rib of its nose is. */
    public double nose() {
        return BonnetLines.NOSE;
    }

    /** The shell's rib {@code at}, from its lower edge on the right over to that on the left. */
    public List<Place> over(final double at) {
        final List<Place> half = right(at);
        final List<Place> all = new ArrayList<>(half);
        half.subList(0, half.size() - 1).reversed().forEach(p -> all.add(p.mirrored()));
        return all;
    }

    /** The right wing's rib {@code at}, begun {@code off} the shell's lower edge, out and down to its own. */
    public List<Place> wing(final double at, final double off) {
        final double base = shell.base().of(at);
        final double along = at - shell.rake().of(at);
        final double out = wings.out().of(along);
        final Place from = new Place(shell.half().of(at) + off, base + off, along);
        final Place corner = new Place(out, Math.min(wings.shoulder().of(along), base), along);
        final Place lip = new Place(out, wings.lip(along), along);
        final double round = Math.min(wings.round().of(along), 0.9 * Math.min(corner.minus(from).length(),
                corner.minus(lip).length()));
        final List<Place> all = new ArrayList<>(straight(from, toward(corner, from, round), SIDE));
        all.addAll(bent(toward(corner, from, round), corner, toward(corner, lip, round)));
        all.addAll(straight(toward(corner, lip, round), lip, SIDE));
        all.add(lip);
        return all;
    }

    /** The shell's rib on the right, from its lower edge up to the middle. */
    private List<Place> right(final double at) {
        final double top = shell.top().of(at);
        final double crown = shell.crown().of(at);
        final double half = shell.half().of(at);
        final double round = shell.round().of(at);
        final Place edge = new Place(half, shell.base().of(at), 0);
        final Place corner = new Place(half - shell.lean().of(at), top - crown, 0);
        final double in = corner.across() - round;
        final Place begun = new Place(in, top - crown * square(in / corner.across()), 0);
        final List<Place> all = new ArrayList<>(straight(edge, toward(corner, edge, round), SIDE));
        all.addAll(bent(toward(corner, edge, round), corner, begun));
        for (int k = 0; k <= TOP; k++) {
            final double across = in * (1 - (double) k / TOP);
            all.add(new Place(across, top - crown * square(across / corner.across()), 0));
        }
        final double deep = top - edge.up();
        return all.stream().map(p -> new Place(p.across(), p.up(), at - shell.rake().of(at) * (top - p.up()) / deep))
                .toList();
    }

    /** The place {@code far} from {@code corner} on the way to {@code to}. */
    private Place toward(final Place corner, final Place to, final double far) {
        return corner.plus(to.minus(corner).unit().times(far));
    }

    /** So many steps from {@code from}, short of {@code to}. */
    private List<Place> straight(final Place from, final Place to, final int steps) {
        final List<Place> all = new ArrayList<>();
        for (int k = 0; k < steps; k++) {
            all.add(from.plus(to.minus(from).times((double) k / steps)));
        }
        return all;
    }

    /** Round a {@code corner}, short of {@code to}. */
    private List<Place> bent(final Place from, final Place corner, final Place to) {
        final List<Place> all = new ArrayList<>();
        for (int k = 0; k < CORNER; k++) {
            final double t = (double) k / CORNER;
            all.add(from.times((1 - t) * (1 - t)).plus(corner.times(2 * t * (1 - t))).plus(to.times(t * t)));
        }
        return all;
    }

    private double square(final double is) {
        return is * is;
    }
}
