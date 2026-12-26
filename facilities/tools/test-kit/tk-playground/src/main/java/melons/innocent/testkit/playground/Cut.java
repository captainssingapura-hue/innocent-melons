package melons.innocent.testkit.playground;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Line;

import java.util.ArrayList;
import java.util.List;

/**
 * A solid laid along a line cut into boxes standing square, which is what it is in the way as. Along a straight line
 * that runs square to the world it is cut across, each box rising no more than a deck's do; along any other it is cut
 * into small columns, one to each time the line passes over.
 *
 * @param laid the solid
 */
record Cut(Laid laid) {

    /** How much a box of a straight one rises at most, and how wide a column of any other is at most. */
    private static final double RISES = 15;
    private static final double WIDEST = 25;
    private static final double HAIR = 1e-6;

    List<Bounds> boxes() {
        final Line line = laid.line();
        final double turned = Math.abs(Math.sin(2 * line.heading(laid.from())));
        return line.bends(laid.from()) == 0 && turned < HAIR ? across(line) : columns(line);
    }

    /** Cut across its line. */
    private List<Bounds> across(final Line line) {
        final double climbs = Math.abs(line.at(laid.to()).up() - line.at(laid.from()).up());
        final int count = (int) Math.max(1, Math.ceil(climbs / RISES));
        final List<Bounds> boxes = new ArrayList<>();
        for (int part = 0; part < count; part++) {
            final double near = laid.from() + (laid.to() - laid.from()) * part / count;
            final double far = laid.from() + (laid.to() - laid.from()) * (part + 1) / count;
            final Spot one = beside(line, near, laid.left());
            final Spot other = beside(line, far, laid.right());
            boxes.add(new Bounds(new Spot(Math.min(one.across(), other.across()),
                    Math.min(laid.bottom(near), laid.bottom(far)), Math.min(one.along(), other.along())),
                    new Spot(Math.max(one.across(), other.across()), Math.max(laid.top(near, laid.left()),
                            laid.top(far, laid.left())), Math.max(one.along(), other.along()))));
        }
        return boxes;
    }

    private Spot beside(final Line line, final double far, final double aside) {
        final double way = line.heading(far);
        return line.at(far).plus(new Spot(aside * Math.cos(way), 0, -aside * Math.sin(way)));
    }

    /** Cut into columns wherever the middle of one is over it. */
    private List<Bounds> columns(final Line line) {
        final double wide = Math.min(WIDEST, (laid.right() - laid.left()) / 2);
        final Spot least = laid.reach().least();
        final Spot most = laid.reach().most();
        final List<Bounds> boxes = new ArrayList<>();
        for (double x = least.across(); x < most.across(); x += wide) {
            for (double z = least.along(); z < most.along(); z += wide) {
                for (final Line.Abreast pass : line.abreast(x + wide / 2, z + wide / 2)) {
                    if (pass.far() >= laid.from() && pass.far() <= laid.to() && pass.aside() >= laid.left()
                            && pass.aside() <= laid.right()) {
                        final double more = Math.abs(line.grade(pass.far())) * wide;
                        boxes.add(new Bounds(new Spot(x, laid.bottom(pass.far()), z), new Spot(x + wide,
                                laid.top(pass.far(), pass.aside()) + more, z + wide)));
                    }
                }
            }
        }
        return boxes;
    }
}
