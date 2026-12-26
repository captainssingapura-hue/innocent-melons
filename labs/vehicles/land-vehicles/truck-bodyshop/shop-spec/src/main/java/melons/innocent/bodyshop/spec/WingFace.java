package melons.innocent.bodyshop.spec;

/**
 * The middle of a bonnet's right wing as a face: each place on it by the shell's rib it is on, and how far down it is
 * counted there, from nought at the shell to {@link #END} at its own lower edge.
 *
 * @param shell the shell's lines
 * @param wings the wing's
 * @param off   how far off the shell's own lower edge it begins
 */
public record WingFace(BonnetLines shell, WingLines wings, double off) {

    /** How a rib is counted down: where it begins to go round its corner, where it has, and where it ends. */
    public static final double TURNS = 30;
    public static final double TURNED = 60;
    public static final double END = 100;
    private static final int TIMES = 60;
    private static final double NEAR = 1e-11;

    /**
     * A place on it as that is counted.
     *
     * @param rib  the shell's rib
     * @param down how far down it
     */
    public record Counted(double rib, double down) {
    }

    /** Its first rib and its last. */
    public double back() {
        return BonnetLines.BACK;
    }

    public double front() {
        return BonnetLines.NOSE;
    }

    /** Where it is on {@code rib}, {@code down} as that is counted. */
    public Place at(final double rib, final double down) {
        final double along = along(rib);
        final Place from = from(rib);
        final Place corner = new Place(wings.out().of(along), Math.min(wings.shoulder().of(along), shell.base()
                .of(rib)), 0);
        final Place lip = new Place(corner.across(), wings.lip(along), 0);
        final double round = Math.min(wings.round().of(along), 0.9 * Math.min(corner.minus(from).length(),
                corner.minus(lip).length()));
        final Place turns = toward(corner, from, round);
        final Place turned = toward(corner, lip, round);
        final Place on;
        if (down <= TURNS) {
            on = between(from, turns, down / TURNS);
        } else if (down < TURNED) {
            final double t = (down - TURNS) / (TURNED - TURNS);
            on = turns.times((1 - t) * (1 - t)).plus(corner.times(2 * t * (1 - t))).plus(turned.times(t * t));
        } else {
            on = between(turned, lip, (down - TURNED) / (END - TURNED));
        }
        return new Place(on.across(), on.up(), along + wings.slant().of(rib) * (from.up() - on.up()));
    }

    /** How the place on it that is seen from the side at {@code along} and {@code up} is counted. */
    public Counted counted(final double along, final double up) {
        double rib = along;
        double off = 1;
        for (int k = 0; k < TIMES && Math.abs(off) > NEAR; k++) {
            off = along + shell.rake().of(rib) - wings.slant().of(rib) * (from(rib).up() - up) - rib;
            rib += off;
        }
        return new Counted(rib, down(rib, up));
    }

    /**
     * How far down {@code rib} it is {@code up}, or where it ends if it is not that high or that low: between a place
     * over that and one under, taken as straight, and closer each time; one that stays twice is counted half.
     */
    private double down(final double rib, final double up) {
        double less = 0;
        double more = END;
        double over = at(rib, less).up() - up;
        double under = at(rib, more).up() - up;
        if (over <= 0 || under >= 0) {
            return over <= 0 ? less : more;
        }
        int stays = 0;
        double down = less;
        for (int k = 0; k < TIMES && more - less > NEAR; k++) {
            down = less + (more - less) * over / (over - under);
            final double off = at(rib, down).up() - up;
            if (Math.abs(off) < NEAR) {
                return down;
            }
            if (off > 0) {
                less = down;
                over = off;
                under = stays > 0 ? under / 2 : under;
                stays = 1;
            } else {
                more = down;
                under = off;
                over = stays < 0 ? over / 2 : over;
                stays = -1;
            }
        }
        return down;
    }

    /** How far along the upper edge of {@code rib} is. */
    private double along(final double rib) {
        return rib - shell.rake().of(rib);
    }

    private Place from(final double rib) {
        return new Place(shell.half().of(rib) + off, shell.base().of(rib) + off, 0);
    }

    private Place between(final Place from, final Place to, final double share) {
        return from.plus(to.minus(from).times(share));
    }

    /** The place {@code far} from {@code corner} on the way to {@code to}. */
    private Place toward(final Place corner, final Place to, final double far) {
        return corner.plus(to.minus(corner).unit().times(far));
    }
}
