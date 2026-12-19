package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * A road, one way, from one end to another, straight from corner to corner between and round each in a curve: told
 * along its left edge. An end that bends is come out of, and into, over a little way. Part of making a specification.
 *
 * @param name    what it is called
 * @param from    the end it goes on from
 * @param to      the end it is to come to
 * @param corners the corners of its left edge, the first on the line its one end heads along and the last on the
 *                other's
 * @param right   how far round its left edge goes where it turns right, in centimetres; nothing, as far as there is
 *                room for
 * @param left    and where it turns left
 * @param ended   how long the bends at its ends are eased out of, and into
 * @param speed   how fast it is made for, in km/h
 * @param camber  how it falls across on a straight, to the right, in percent
 * @param banked  and in a curve, into it
 * @param wide    how far round a curve goes at the least that is not banked, in centimetres
 */
public record Drawn(String name, End from, End to, List<Corner> corners, double right, double left, double ended,
                    double speed, double camber, double banked, double wide) implements Scalar {

    /** Over how long at the least it comes from how an end falls across to its own fall, in centimetres. */
    private static final double LEANS = 2_000;
    /** And for each km/h twice over: the faster it is, the more gently. */
    private static final double GENTLY = 1.7;
    private static final double SHARE = 0.49;
    /** How near it is to come to its end, in centimetres. */
    private static final double NEAR = 0.01;
    private static final double NOTHING = 1e-12;

    public Drawn {
        corners = List.copyOf(corners);
    }

    /** Banked in every curve, however wide. */
    public Drawn(final String name, final End from, final End to, final List<Corner> corners, final double right,
                 final double left, final double ended, final double speed, final double camber, final double banked) {
        this(name, from, to, corners, right, left, ended, speed, camber, banked, Double.POSITIVE_INFINITY);
    }

    /**
     * The same, its corners two: each so far from an end, on the line that heads along. So it goes from the one line to
     * the other, whatever lies between them.
     */
    public Drawn swung(final double far) {
        final End first = relaxed(from, Side.LEFT);
        final End last = relaxed(to.reversed(), Side.RIGHT).reversed();
        return new Drawn(name, from, to, List.of(on(first, far), on(last, -far)), right, left, ended, speed, camber,
                banked, wide);
    }

    private Corner on(final End end, final double far) {
        final double way = StrictMath.toRadians(end.at().heading());
        return new Corner(end.at().x() + far * StrictMath.sin(way), end.at().z() + far * StrictMath.cos(way));
    }

    /** It, rising and falling as {@code profile} has it. */
    public Trace trace(final Rising profile) {
        final List<Step> bends = new ArrayList<>(List.of(new Step(easing(from), 0)));
        final Leaning leaning = new Leaning(from.fall().percent(), camber, Math.max(LEANS, GENTLY * speed * speed));
        final Line line = line();
        double on = line.far(0);
        double gone = easing(from);
        for (int k = 1; k <= corners.size(); k++) {
            final Turning.Curve curve = curve(line, k);
            final double sign = Math.signum(line.turned(k));
            if (on < curve.taken()) {
                throw new IllegalArgumentException(name + " has no room for its curve " + k + ": " + (curve.taken()
                        - on) / 100 + " m too little");
            }
            bends.addAll(List.of(new Step(on - curve.taken(), 0), new Step(curve.eased(), sign / curve.radius()),
                    new Step(curve.round(), sign / curve.radius()), new Step(curve.eased(), 0)));
            final double begun = gone + on - curve.taken() + curve.eased();
            if (curve.radius() < wide) {
                leaning.banked(begun, begun + curve.round(), sign * banked);
            }
            gone = begun + curve.round() + curve.eased();
            on = line.far(k) - curve.taken();
        }
        if (on < 0) {
            throw new IllegalArgumentException(name + " has no room after its last curve: " + -on / 100 + " m");
        }
        bends.addAll(List.of(new Step(on, 0), new Step(easing(to), to.bend().value())));
        return arrived(bends, leaning.ended(gone + on + easing(to), to.fall().percent()), profile);
    }

    /** From where it is out of the bend at its one end, by its corners, to where it goes into that at the other. */
    private Line line() {
        final End first = relaxed(from, Side.LEFT);
        final End last = relaxed(to.reversed(), Side.RIGHT).reversed();
        final List<Corner> places = new ArrayList<>(List.of(new Corner(first.at().x(), first.at().z())));
        places.addAll(corners);
        places.add(new Corner(last.at().x(), last.at().z()));
        return new Line(places, false);
    }

    private Turning.Curve curve(final Line line, final int k) {
        final double turn = line.turned(k);
        final double stated = turn > 0 ? right : left;
        final Turning turning = new Turning(speed, from.lanes());
        return turning.curve(stated > 0 ? stated : turning.widest(turn, SHARE * Math.min(line.far(k - 1), line.far(k))),
                turn);
    }

    /** With its rises, if it comes to where it is to. */
    private Trace arrived(final List<Step> bends, final List<Step> falls, final Rising profile) {
        final Trace flat = new Trace(name, from, Side.RIGHT, bends, List.of(), falls);
        final End end = flat.at(flat.length());
        final double off = StrictMath.hypot(end.at().x() - to.at().x(), end.at().z() - to.at().z());
        if (off > NEAR) {
            throw new IllegalArgumentException(name + " comes " + off / 100 + " m from its end: its corners are not on"
                    + " the lines its ends are on");
        }
        return new Trace(name, from, Side.RIGHT, bends, profile.slopes(flat), falls);
    }

    private double easing(final End end) {
        return Math.abs(end.bend().value()) < NOTHING ? 0 : ended;
    }

    /** Where a road that goes on from {@code end}, told along that edge, comes out of its bend. */
    private End relaxed(final End end, final Side along) {
        final End level = new End(end.at(), new Grade(0), new Crossfall(0), end.bend(), end.lanes());
        return easing(end) == 0 ? level : new PlainSection("an end", level, new Run(ended, new Curvature(0),
                new Grade(0), new Crossfall(0)), along, end.lanes()).works().out(Way.MAIN);
    }
}
