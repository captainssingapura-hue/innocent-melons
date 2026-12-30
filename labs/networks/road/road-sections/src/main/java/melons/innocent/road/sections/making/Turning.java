package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;

import java.util.List;

/**
 * How a road goes round the corners of a line: eased into each curve and out of it as its speed asks. Part of making a
 * specification.
 *
 * @param speed how fast it is made for, in km/h
 * @param lanes what lies across it
 */
record Turning(double speed, Lanes lanes) implements Scalar {

    private static final double WIDEST = 1e8;
    /** How tight a curve may be that is driven, in centimetres; and one on foot, up to how many km/h. */
    private static final double TIGHTEST = 500;
    private static final double ON_FOOT = 220;
    private static final double WALKED = 7;
    private static final int HALVED = 60;
    /** How much longer it is eased than it must be. */
    private static final double EASY = 1.02;

    /**
     * A curve round a corner.
     *
     * @param radius how far round it is, in centimetres
     * @param eased  how long it is eased, into it and out of it alike
     * @param round  how long it is round between
     * @param taken  how far from the corner it begins, and ends
     */
    record Curve(double radius, double eased, double round, double taken) {
    }

    /** The curve round a corner where the line turns so far, in degrees, to the right above nothing. */
    Curve curve(final double radius, final double turn) {
        final double all = StrictMath.toRadians(Math.abs(turn));
        final double eased = eased(radius);
        final double round = all * radius - eased;
        if (round < 0) {
            throw new IllegalArgumentException("a corner of " + turn + " degrees is too little to be eased into, "
                    + radius / 100 + " m round");
        }
        // gone round from nought, heading along the map, to the right
        End at = new End(new Pose(0, 0, 0, 0), new Grade(0), new Crossfall(0), new Curvature(0), lanes);
        for (final Step step : List.of(new Step(eased, 1 / radius), new Step(round, 1 / radius), new Step(eased, 0))) {
            at = step.length() > 0 ? new PlainSection("a curve", at, new Run(step.length(), new Curvature(step.to()),
                    new Grade(0), new Crossfall(0)), lanes).works().out(Way.MAIN) : at;
        }
        return new Curve(radius, eased, round, at.at().x() / StrictMath.sin(all));
    }

    private double eased(final double radius) {
        return EASY * new Spiral(new Curvature(0), new Curvature(1 / radius)).length(new Design(speed, lanes.width()));
    }

    /** How far round a curve can go at the most that begins no further than {@code room} from its corner. */
    double widest(final double turn, final double room) {
        final double all = StrictMath.toRadians(Math.abs(turn));
        double low = speed > WALKED ? TIGHTEST : ON_FOOT;
        double high = WIDEST;
        for (int k = 0; k < HALVED; k++) {
            final double middle = StrictMath.sqrt(low * high);
            // one too tight to be eased into is to be wider, whatever room there is
            final boolean fits = eased(middle) > all * middle || curve(middle, turn).taken() <= room;
            low = fits ? middle : low;
            high = fits ? high : middle;
        }
        return low;
    }
}
