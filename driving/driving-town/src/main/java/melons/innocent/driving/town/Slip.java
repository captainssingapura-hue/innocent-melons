package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * A road that leaves one road on its right and joins another on its right, turning between them, where traffic keeps
 * right: to the right, past the corner of a junction, so that the turn never waits, or round a loop of three quarters,
 * as a cloverleaf turns left; or to the left, over the roads it leaves and joins, as a stack turns left. It leaves
 * the one's outer lane and joins the other's, each lane parting in two and coming together again; it goes straight on
 * from the one, round, and straight on into the other.
 *
 * @param street  what it is, of its lanes; its name the road's own
 * @param from    the road it leaves
 * @param to      the road it joins
 * @param off     about where it leaves, across the map and along it, in metres
 * @param on      about where it joins
 * @param radius  how far round its line goes, in centimetres; nothing, as far as there is room for, all but a little
 * @param turning which way it turns
 * @param side    on which side of them it leaves the one and joins the other
 * @param split   how far along it the left of its lanes leaves it, one fewer going on; nothing, none leaves it
 * @param merge   how far short of its end a lane joins it on the left, one more going on; nothing, none joins it
 */
record Slip(Street street, String from, String to, Sweep.Spot off, Sweep.Spot on, double radius, Side turning,
            Side side, double split, double merge) implements Scalar {

    private static final double METRE = 100;
    /** How much of the widest it could be a curve as wide as may be is. */
    private static final double WIDEST = 0.97;

    /** Turning right, leaving and joining on the right, as many lanes all along. */
    Slip(final Street street, final String from, final String to, final Sweep.Spot off, final Sweep.Spot on,
         final double radius) {
        this(street, from, to, off, on, radius, Side.RIGHT, Side.RIGHT, 0, 0);
    }

    /** Where it leaves and where it joins, on the roads as they are laid out on {@code flat}: as near as can be. */
    List<Fork> forks(final Layout flat) {
        return List.of(new Fork(left(), from, new Along(flat.lines().get(from)).nearest(off), side),
                new Fork(joined(), to, new Along(flat.lines().get(to)).nearest(on), side));
    }

    /** It as it will do until it is known where its forks are: straight, as many lanes. */
    Road unknown() {
        return road(List.of(new Section(METRE * METRE, street.laid())));
    }

    /** It, its forks where they are on {@code layout}. */
    Road road(final Layout layout) {
        final Pose start = layout.forked(layout.network().fork(left()).orElseThrow()).orElseThrow().gate();
        final Pose finish = layout.forked(layout.network().fork(joined()).orElseThrow()).orElseThrow().gate();
        final double right = ((finish.heading() - start.heading()) % 360 + 360) % 360;
        final double turn = turning == Side.RIGHT ? right : right - 360;
        // the straights shorten as the curve widens, evenly: as wide as leaves each some way, where it is to be widest
        final double[] none = straights(start, finish, turn, 0);
        final double[] one = straights(start, finish, turn, 1);
        final double round = radius > 0 ? radius : WIDEST * Math.min(none[0] / (none[0] - one[0]), none[1]
                / (none[1] - one[1]));
        final double[] straights = straights(start, finish, turn, round);
        if (straights[0] < 0 || straights[1] < 0) {
            throw new IllegalArgumentException(street.name() + " has no room to go round " + round + ": "
                    + straights[0] + " on and " + straights[1] + " into");
        }
        return road(narrowed(List.of(new Section(straights[0], street.laid()), new Course(List.of(), 0).curve(round,
                turn, street.laid()), new Section(straights[1], street.laid()))));
    }

    /**
     * How far it goes straight on from {@code start}, and straight into {@code finish}, going {@code turn} round
     * between, {@code round} round, its middle on the side it turns to.
     */
    private double[] straights(final Pose start, final Pose finish, final double turn, final double round) {
        final double one = Math.toRadians(start.heading());
        final double other = Math.toRadians(finish.heading());
        final double end = Math.toRadians(start.heading() + turn);
        final double signed = Math.signum(turn) * round;
        final double dx = finish.x() - start.x() - signed * (StrictMath.cos(one) - StrictMath.cos(end));
        final double dz = finish.z() - start.z() - signed * (StrictMath.sin(end) - StrictMath.sin(one));
        final double cross = StrictMath.sin(one) * StrictMath.cos(other) - StrictMath.cos(one) * StrictMath.sin(other);
        return new double[] {(dx * StrictMath.cos(other) - dz * StrictMath.sin(other)) / cross,
                (dz * StrictMath.sin(one) - dx * StrictMath.cos(one)) / cross};
    }

    /**
     * {@code sections}, one lane fewer, the left, from {@link #split} along them, or their start, to {@link #merge}
     * short of their end, or their end.
     */
    private List<Section> narrowed(final List<Section> sections) {
        if (!(split > 0) && !(merge > 0)) {
            return sections;
        }
        final double length = sections.stream().mapToDouble(section -> section.length().or(0.0)).sum();
        final List<Laid> fewer = new ArrayList<>(street.laid());
        fewer.set(1, new Laid(0));
        final List<Section> narrowed = new ArrayList<>();
        double begins = 0;
        for (final Section section : sections) {
            final double ends = begins + section.length().or(0.0);
            double from = begins;
            for (final double cut : new double[] {split, length - merge, ends}) {
                if (cut > from && cut <= ends) {
                    final Section piece = section.then(cut - from);
                    final double middle = (from + cut) / 2;
                    narrowed.add(middle > split && middle < length - merge ? piece.across(fewer) : piece);
                    from = cut;
                }
            }
            begins = ends;
        }
        return narrowed;
    }

    private Road road(final List<Section> sections) {
        return new Road(street.name(), street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Gate(left(), Fork.GATE), new End.Gate(joined(), Fork.GATE), sections, List.of(), List.of());
    }

    private String left() {
        return street.name() + " off";
    }

    private String joined() {
        return street.name() + " on";
    }
}
