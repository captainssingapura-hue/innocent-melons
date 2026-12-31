package melons.innocent.road.sections.making;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Lengths of a road made one section, and one made lengths, lie where the road did: within a curve as well. */
class JoiningTest {

    private static final Lanes LANES = new Lanes(2, 350, 50);
    private static final double WHOLE = 30_000;

    private final PlainSection road = new PlainSection("a road into a bend", new End(new Pose(0, 0, 500, 30), new Grade(
            1), new Crossfall(2), new Curvature(0), LANES), new Line(List.of(new Step(10_000, 0), new Step(8_000,
                    1 / 40_000.0), new Step(12_000, 1 / 40_000.0)), List.of(new Step(15_000, 1), new Step(5_000, -3),
                            new Step(10_000, -3)), List.of(new Step(10_000, 2), new Step(8_000, -5), new Step(12_000,
                                    -5))), Side.LEFT, LANES);

    @Test
    void cutWhereItIsStillLeaningOverItLiesAsItDid() {
        final double cut = 13_000;
        final PlainSection first = part(0, cut);
        final PlainSection second = part(cut, WHOLE);
        assertEquals(first.line().falls().getLast().going(), second.line().going(), 1e-12);
        lies(first, 0);
        lies(second, cut);
    }

    @Test
    void andJoinedAgainItIsToldByNoMorePlacesThanItWas() {
        final PlainSection again = new Joining(List.of(length(road, 0, 10_000), length(road, 10_000, 15_000), length(
                road, 15_000, WHOLE))).as("again");
        lies(again, 0);
        // the straight, and the bend it eases into and stays in; and one place more where it was cut as it leaned over
        assertEquals(3, again.line().bends().size());
        assertEquals(3, again.line().slopes().size());
        assertEquals(4, again.line().falls().size());
    }

    @Test
    void whatIsNotAlikeAcrossIsNotJoined() {
        final PlainSection wider = new PlainSection("wider", road.from(), road.line(), Side.RIGHT, LANES);
        final List<Joining.Length> both = List.of(length(road, 0, 100), length(wider, 0, 100));
        assertThrows(IllegalArgumentException.class, () -> new Joining(both));
    }

    private Joining.Length length(final PlainSection of, final double from, final double to) {
        return new Joining.Length(of, from, to);
    }

    private PlainSection part(final double from, final double to) {
        return new Joining(List.of(length(road, from, to))).as("a part");
    }

    /** Both edges of {@code part} are where the road's are, that it is of from {@code from} on. */
    private void lies(final PlainSection part, final double from) {
        final Lengthwise all = (Lengthwise) road.works();
        final Lengthwise one = (Lengthwise) part.works();
        for (double s = 1; s < one.length() - 2; s += 137) {
            final List<List<Pose>> was = all.lines(1_000, from + s, from + s + 1);
            final List<List<Pose>> is = one.lines(1_000, s, s + 1);
            for (int edge = 0; edge < was.size(); edge++) {
                final Pose there = was.get(edge).getFirst();
                final Pose here = is.get(edge).getFirst();
                assertEquals(0, Math.hypot(there.x() - here.x(), there.z() - here.z()), 1e-3);
                assertEquals(there.up(), here.up(), 1e-3);
            }
        }
    }
}
