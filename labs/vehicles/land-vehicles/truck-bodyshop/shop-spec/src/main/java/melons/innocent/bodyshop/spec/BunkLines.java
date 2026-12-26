package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * A sleeper's bed said as figures, in the cab's own frame, in centimetres: across behind the seats, on the rails under
 * the side windows, where there is more room between the skins than between the posts; the lockers that open outside
 * under it; and in front two straps from floor to roof with a net between. The law asks a mattress of 75 in by 24 at
 * least, of foam 4 in thick, with 24 in over it, and that the straps bear 6,000 lb ahead. All else is chosen.
 *
 * @param cell     the cell it is in
 * @param half     how far out its ends are
 * @param back     where its back edge is
 * @param front    and its front one
 * @param beam     how big its beams are, outside
 * @param mattress how thick its mattress is
 * @param panel    the sheet under its front
 * @param strap    the straps
 * @param net      the net between them
 */
public record BunkLines(SafetyCell cell, double half, double back, double front, double beam, double mattress,
                        Panel panel, Strap strap, Net net) {

    /**
     * The sheet under its front: with an opening either side of the middle.
     *
     * @param half    how far out it goes
     * @param opening the right opening, out and up over the floor
     * @param flange  how broad the edges are that it stands on and bears by
     */
    public record Panel(double half, Traced opening, double flange) {
    }

    /**
     * A strap.
     *
     * @param out    how far out it is
     * @param along  how far along its foot is
     * @param wide   how wide it is
     * @param thick  and how thick
     * @param buckle how high its buckle's middle is
     * @param size   how big that is: across, up and along
     * @param tab    how high what it ends on is
     */
    public record Strap(double out, double along, double wide, double thick, double buckle, Place size, double tab) {
    }

    /**
     * The net: straps as wide as the others, in rows and columns.
     *
     * @param half    how far out it goes
     * @param columns how far out the middles of those that are not its edges are
     * @param rows    how high the middles of its rows are
     */
    public record Net(double half, List<Double> columns, List<Double> rows) {

        public Net {
            columns = List.copyOf(columns);
            rows = List.copyOf(rows);
        }
    }

    /** The bed in a sleeper of {@code cell}. */
    public BunkLines(final SafetyCell cell) {
        this(cell, 99.5, -121.5, -39, 4, 14, new Panel(93, new Traced(8, 48, 9, 37).rounded(4), 4),
                new Strap(72, -35, 5, 0.25, 128, new Place(6.5, 8, 2), 4),
                new Net(74.5, List.of(-24.0, 24.0), List.of(86.0, 101.0, 116.0)));
    }

    /** How high the rails' tops are that it is on. */
    public double low() {
        final CellBar rail = bar(SleeperBars.WAIST);
        return rail.line().getFirst().up() + rail.section().deep() / 2;
    }

    /** How high the mattress's underside is, on a sheet {@code thick}. */
    public double lain(final double thick) {
        return low() + beam + thick;
    }

    /**
     * The mattress's section, from its middle ahead and up from its underside: {@code in} from the bed's edges, its own
     * {@code round}.
     */
    public Traced lying(final double in, final double round) {
        final double wide = (front - back) / 2 - in;
        return new Traced(-wide, wide, 0, mattress).rounded(round);
    }

    /** How far along the bow is that the straps end under. */
    public double hung() {
        return bow().line().getFirst().along();
    }

    /** How high that bow's underside is, {@code out}. */
    public double under(final double out) {
        final List<Place> line = bow().line();
        for (int k = 1; k < line.size(); k++) {
            final Place from = line.get(k - 1);
            final Place to = line.get(k);
            if (out <= from.across() && out >= to.across()) {
                final double slope = (to.up() - from.up()) / (to.across() - from.across());
                return from.up() + slope * (out - from.across()) - bow().section().deep() / 2 * Math.hypot(1, slope);
            }
        }
        throw new IllegalArgumentException("no bow " + out + " out");
    }

    /** What the bow is called that the straps end under: the one over the side posts. */
    public String over() {
        return SleeperBars.bow(2);
    }

    private CellBar bow() {
        return bar(over());
    }

    private CellBar bar(final String name) {
        return cell.bars().stream().filter(b -> b.name().equals(name)).findFirst().orElseThrow();
    }
}
