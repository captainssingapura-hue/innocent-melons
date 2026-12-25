package com.example.fxsuite.vulkan.term;

import com.example.fxsuite.vulkan.view.Skyways;

import java.util.List;
import java.util.function.Function;

/**
 * A thing pictured from every way there is over level, as a card that is turned to the eye wears it: one sheet with a
 * picture of it from each way of a grid ({@link Skyways}), side by side, {@code facts} the layers of all. The eye sees
 * it from between three of those ways, and what the card says at a point is what the three pictures say there, each by
 * its share: a point that only one of them shows is as much there as that one's share is. So as the eye goes round
 * nothing changes at once; and what stands far before or behind the thing's middle is seen twice or three times, a
 * little apart, wherever the eye is not on one of the ways itself.
 *
 * <p>What a point of the card is told, is told by the vertex shader that turns it ({@code at}: where the point is from
 * the thing's middle, in the thing's own frame, of how far the thing reaches; {@code faces}: the way to the eye, in
 * the world; {@code turned}: how far round the thing itself stands). Each picture is read where the eye's line through
 * the point goes through that picture's own plane, which stands at the thing's middle; and, so many times as is asked,
 * again where it goes through the thing as deep as the last reading said it is.
 *
 * <p>Worked out once, when it is made: each number it says shares all it can with the rest.
 */
public final class Allround {

    /**
     * How the sheet is laid out.
     *
     * @param facts  what it says of each point, a layer to each, in their order; how much is the thing is one
     * @param ways   the ways it has pictures from
     * @param margin how much further than the thing reaches each picture goes, of that
     * @param behind how far behind its own plane a picture's least height is, of how far the thing reaches
     * @param before how far before it its greatest is
     * @param set    how far further off than the next every other picture was taken, as a chequer's squares go by turns
     */
    public record Sheet(List<Fact> facts, Skyways ways, double margin, double behind, double before, double set) {

        public Sheet {
            facts = List.copyOf(facts);
            if (!facts.contains(Fact.RELIEF)) {
                throw new IllegalArgumentException("a thing seen from every way is there or not: " + facts);
            }
        }
    }

    private static final String FACES = "faces";
    private static final String TURNED = "turned";
    private static final int CORNERS = 3;
    /** No point is taken to be less there than this, where how much each picture says is shared out. */
    private static final double LEAST = 1e-4;

    private final Sheet laid;
    private final int deep;
    private final double sharp;
    private final List<Side> sides;
    private final Real there;

    /**
     * What the sheet {@code laid} so says, its pictures' own depth gone by {@code deep} times: nothing, for not; and
     * the nearest of the three counting for more than its share the more {@code sharp} is over one.
     */
    public Allround(final Sheet laid, final int deep, final double sharp) {
        this.sharp = sharp;
        this.laid = laid;
        this.deep = deep;
        this.sides = sides();
        this.there = sides.stream().map(this::hiding).reduce(Real::plus).orElseThrow();
    }

    /** What is told of one of the three ways: its picture as it is read there, its own ways, and its share. */
    private record Side(Baked read, Turned ways, Real share) {
    }

    /** The three ways of one of the pictures, in the world, the thing standing as it does. */
    private record Turned(Direction across, Direction up, Direction out) implements Ways {
    }

    private Three three(final Real x, final Real y, final Real z) {
        return new Three(new Applied(Shaped.JOINED, List.of(x.node(), y.node(), z.node())));
    }

    /** {@code own}, a way in the thing's own frame, in the world's. */
    private Direction inWorld(final Three own) {
        final Three told = new Three(new Given(TURNED, CORNERS));
        final Real cosine = told.picked(Shaped.FIRST);
        final Real sine = told.picked(Shaped.SECOND);
        final Real x = own.picked(Shaped.FIRST);
        final Real z = own.picked(Shaped.THIRD);
        return new Direction(three(x.times(cosine).less(z.times(sine)), own.picked(Shaped.SECOND), x.times(sine)
                .plus(z.times(cosine))).node());
    }

    /** The way to the eye in the thing's own frame. */
    private Three toEye() {
        final Three told = new Three(new Given(TURNED, CORNERS));
        final Real cosine = told.picked(Shaped.FIRST);
        final Real sine = told.picked(Shaped.SECOND);
        final Three way = new Three(new Given(FACES, CORNERS)).unit();
        final Real x = way.picked(Shaped.FIRST);
        final Real z = way.picked(Shaped.THIRD);
        return three(x.times(cosine).plus(z.times(sine)), way.picked(Shaped.SECOND), z.times(cosine).less(x.times(
                sine)));
    }

    private Real size(final Real of) {
        return of.most(of.times(-1));
    }

    /** The three ways the eye's own lies among, as {@link Skyways#near} has them, with what each picture says. */
    private List<Side> sides() {
        final Three toEye = toEye();
        final Real x = toEye.picked(Shaped.FIRST);
        final Real z = toEye.picked(Shaped.THIRD);
        final Real all = size(x).plus(size(z)).plus(toEye.picked(Shaped.SECOND).most(new Real(0))
                .times(laid.ways().low()));
        final Real last = new Real(laid.ways().across() - 1);
        final Real column = x.plus(z).over(all).plus(new Real(1)).times(0.5).held(0, 1).times(last);
        final Real row = x.less(z).over(all).plus(new Real(1)).times(0.5).held(0, 1).times(last);
        final Real left = column.floored().least(new Real(laid.ways().across() - 2));
        final Real top = row.floored().least(new Real(laid.ways().across() - 2));
        final Real over = column.less(left);
        final Real down = row.less(top);
        final Real wide = over.past(down);
        final Real one = new Real(1);
        final Real first = one.less(over.most(down)).raised(sharp);
        final Real second = size(over.less(down)).raised(sharp);
        final Real third = over.least(down).raised(sharp);
        final Real whole = first.plus(second).plus(third);
        return List.of(side(left, top, first.over(whole), toEye),
                side(left.plus(wide), top.plus(one.less(wide)), second.over(whole), toEye),
                side(left.plus(one), top.plus(one), third.over(whole), toEye));
    }

    private Side side(final Real column, final Real row, final Real share, final Three toEye) {
        final Real one = column.times(2.0 / (laid.ways().across() - 1)).less(new Real(1));
        final Real other = row.times(2.0 / (laid.ways().across() - 1)).less(new Real(1));
        final Real x = one.plus(other).times(0.5).plus(new Real(Skyways.LEANS));
        final Real z = one.less(other).times(0.5);
        final Three out = three(x, new Real(1).less(size(x)).less(size(z)).most(new Real(0)).over(laid.ways().low()),
                z).unit();
        final Three right = three(out.picked(Shaped.THIRD).times(-1), new Real(0), out.picked(Shaped.FIRST)).unit();
        final Three up = new Three(new Direction(right.node()).crossed(new Direction(out.node())).node());
        final Three at = new Three(new Seen().at().node());
        final Real toward = toEye.dot(out);
        final Real behind = at.dot(out).times(-1).over(toward);
        Baked read = read(column, row, at.plus(toEye.scaled(behind)), right, up);
        for (int again = 0; again < deep; again++) {
            final Real high = read.share(Share.HEIGHT).times(laid.before() + laid.behind()).less(new Real(laid
                    .behind())).plus(column.plus(row).times(0.5).part().times(2 * laid.set()));
            // no further than the thing reaches; where nothing of it is, the picture says what the nearest of it does
            final Real further = high.held(-1, 1).over(toward);
            read = read(column, row, at.plus(toEye.scaled(behind.plus(further))), right, up);
        }
        return new Side(read, new Turned(inWorld(right), inWorld(up), inWorld(out)), share);
    }

    /** The picture in a column and a row read where {@code at} falls on it, and never past its own margin. */
    private Baked read(final Real column, final Real row, final Three at, final Three right, final Three up) {
        final double most = 1 + laid.margin() / 2;
        final double whole = 2 * (1 + laid.margin());
        return new Baked(laid.facts(), column.plus(new Real(0.5)).plus(at.dot(right).held(-most, most).over(whole))
                .over(laid.ways().across()), row.plus(new Real(0.5)).less(at.dot(up).held(-most,
                        most).over(whole)).over(laid.ways()
                        .across()));
    }

    /** How much of a point the thing is. */
    public Real there() {
        return there;
    }

    private Real hiding(final Side side) {
        return side.read().share(Share.COVER).times(side.share());
    }

    /** What the three say, each by how much of the point it says is the thing. */
    private Three evened(final Function<Side, Three> of) {
        final Real all = there.most(new Real(LEAST));
        return sides.stream().map(side -> of.apply(side).scaled(hiding(side).over(all))).reduce(Three::plus)
                .orElseThrow();
    }

    private Real evenly(final Function<Side, Real> of) {
        return evened(side -> new Three(1, 1, 1).scaled(of.apply(side))).picked(Shaped.FIRST);
    }

    /** Its colour. */
    public Colour colour() {
        return new Colour(evened(side -> new Three(side.read().colour().node())).node());
    }

    /** Which way it faces, in the world: as long as the ways it stands for lie together. */
    public Direction facing() {
        return new Direction(evened(side -> new Three(side.ways().facing(side.read().facing()).node())).node());
    }

    /** How much of the open sky it sees past the rest of the thing. */
    public Real sky() {
        return evenly(side -> side.read().share(Share.SHADE));
    }

    /** How much of the sun reaches it past the rest of the thing; all, where the sheet does not say. */
    public Real sunned() {
        return laid.facts().contains(Fact.HORIZON) ? evenly(side -> side.read().sunned(side.ways())) : new Real(1);
    }
}
