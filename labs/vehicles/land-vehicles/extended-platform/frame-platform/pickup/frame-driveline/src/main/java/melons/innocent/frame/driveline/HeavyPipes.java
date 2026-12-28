package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Bends;
import melons.innocent.parts.forms.Course;
import melons.innocent.parts.forms.Section;
import melons.innocent.parts.forms.Vessel;
import melons.innocent.powertrain.petrol.ManifoldSize;

import java.util.List;

/**
 * Where the heavy pickup's exhaust goes and how big it is. Its pipes are as wide as those sold to replace them, 2 3/4
 * inch from each bank and 3 1/2 after the silencer; which side of what they go is as photographs have it. The rest is
 * chosen: placed from the front axle as far as the silencer, for the cab is the same on any wheelbase, and from the
 * rear one behind it.
 *
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 * @param wheelbase how far behind the front axle the rear one is
 */
public record HeavyPipes(double ground, double wheelbase) {

    /** How far round its pipes are, from each bank and after the silencer; their walls; how round they are bent. */
    static final double BRANCH = 3.49;
    static final double PIPE = 4.445;
    static final double WALL = 0.16;
    static final double BENT = 7;
    static final double SWEPT = 14;
    /** Its manifolds, cast of iron. */
    static final ManifoldSize MANIFOLDS = new ManifoldSize(1, 5.5, 5, 1.35, 6, 2.9, 0.4, 6, 5);
    static final ManifoldEnd ENDS = new ManifoldEnd(29.5, 44, -40, new Vec3(0, -0.8, -0.6));
    /** How wide and how high the silencer is; how square its section is. */
    private static final double WIDE = 36;
    private static final double HIGH = 20;
    private static final double SQUARE = 3;
    /** Where it begins and ends; how much of each end is drawn in; how far a pipe goes into it. */
    private static final double FROM = -150;
    private static final double TO = -222;
    private static final double END = 3;
    private static final double IN = 1;

    /**
     * How long and how big it is, as what is heard of it depends on. In centimetres, its silencer's room in cubic
     * metres.
     *
     * @param right  the right bank's pipe, from its manifold's flange to the silencer
     * @param left   the left bank's
     * @param tail   from there out to the open air
     * @param after  how much of that is after the silencer
     * @param across how wide that is inside
     * @param room   the silencer's room
     */
    public record Lengths(double right, double left, double tail, double after, double across, double room) {
    }

    /** All of it measured along its middle. */
    public Lengths lengths() {
        final double after = left().minus(outlet().at()).length() + along(tail(), SWEPT);
        return new Lengths(branch(0), branch(1), FROM - TO + after, after, 2 * (PIPE - WALL),
                new Weighing().volume(silencer(48).inside()) / 1e6);
    }

    private double branch(final int bank) {
        final Flange from = new Flange(place(side(bank) * ENDS.out(), ENDS.up(),
                ENDS.along()), ENDS.way());
        return along(toConverter(bank, from), BENT) + end(bank).minus(start(bank)).length()
                + along(toSilencer(bank), BENT) + entered(inlet(bank)).minus(inlet(bank).at()).length() - IN;
    }

    private double along(final List<Vec3> corners, final double bent) {
        final List<Vec3> path = new Bends(corners, bent).course().through();
        double length = 0;
        for (int k = 1; k < path.size(); k++) {
            length += path.get(k).minus(path.get(k - 1)).length();
        }
        return length;
    }

    /** From a manifold's flange {@code from} into bank {@code bank}'s converter. */
    List<Vec3> toConverter(final int bank, final Flange from) {
        return List.of(from.at(), from.at().plus(from.way().times(8)), start(bank).minus(through(bank).times(5)),
                start(bank).plus(through(bank).times(0.5)));
    }

    /** The converter: beside the gearbox's bell and the front of its case, over where the front shaft goes. */
    Vessel converter(final int bank, final int round) {
        final Vec3 a = start(bank);
        final Vec3 b = end(bank);
        final Vec3 in = through(bank).times(3);
        return new Vessel(new Course(List.of(a, a.plus(in), b.minus(in), b), 1), List.of(new Section(7.4),
                new Section(12.4), new Section(12.4), new Section(7.4)), WALL, round);
    }

    /** From it to the silencer's front: the right one back over the crossmember, the left one across to beside it. */
    List<Vec3> toSilencer(final int bank) {
        final Vec3 from = end(bank).minus(through(bank).times(0.5));
        return bank == 0 ? List.of(from, place(26.5, 25, -97), place(26, 15.5, -112), inlet(0).at())
                : List.of(from, place(-24.5, 28.5, -101), place(-17, 28, -110.6), place(-9, 16.5, -110.6),
                        place(-3, 15.3, -109), place(15, 15.5, -109), inlet(1).at());
    }

    /** Where bank {@code bank}'s pipe is bolted to the silencer's. */
    Flange inlet(final int bank) {
        return new Flange(place(bank == 0 ? 26 : 15, 15.5, -142), new Vec3(0, 0, -1));
    }

    /** Where the pipe bolted on at {@code inlet} ends in the silencer. */
    Vec3 entered(final Flange inlet) {
        return new Vec3(inlet.at().x(), inlet.at().y(), FROM - IN);
    }

    Vessel silencer(final int round) {
        return new Vessel(new Course(List.of(middle(FROM), middle(FROM - END), middle(TO + END), middle(TO)), 1),
                List.of(new Section(WIDE - 4, HIGH - 4, SQUARE), new Section(WIDE, HIGH, SQUARE),
                        new Section(WIDE, HIGH, SQUARE), new Section(WIDE - 4, HIGH - 4, SQUARE)), WALL, round);
    }

    /** Where the pipe out of the silencer begins, in it, and where the tailpipe is bolted to that. */
    Vec3 left() {
        return middle(TO + IN);
    }

    Flange outlet() {
        return new Flange(middle(-262), new Vec3(0, 0, -1));
    }

    /** On from there: up over the axle, and down and out under the spring. */
    List<Vec3> tail() {
        return List.of(outlet().at(), back(27, 15.5, 60), back(27, 24, 26), back(27, 24, -8), back(41, 4, -40),
                back(50, -11, -58), back(88, -12, -72));
    }

    /** Where hanger {@code which} is fixed to the pipe. */
    Vec3 held(final int which) {
        return switch (which) {
            case 0 -> place(30, 16, -231);
            case 1 -> back(30, 16.5, 88);
            default -> back(41, 11, -35);
        };
    }

    private Vec3 start(final int bank) {
        return place(side(bank) * 26.5, 31.5, -57);
    }

    private Vec3 end(final int bank) {
        return place(side(bank) * 26.5, 26.5, -88);
    }

    private Vec3 through(final int bank) {
        return end(bank).minus(start(bank)).unit();
    }

    /** The right bank first. */
    private double side(final int bank) {
        return bank == 0 ? 1 : -1;
    }

    private Vec3 middle(final double along) {
        return place(27, 15.5, along);
    }

    /** The place {@code out} to the right and {@code up} over the bottom of the rails' middle. */
    private Vec3 place(final double out, final double up, final double along) {
        return new Vec3(out, ground + up, along);
    }

    /** The same, {@code ahead} of the rear axle. */
    private Vec3 back(final double out, final double up, final double ahead) {
        return place(out, up, ahead - wheelbase);
    }
}
