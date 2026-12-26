package melons.innocent.houses.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.tenancies.core.Cut;
import melons.innocent.tenancies.core.Flights;
import melons.innocent.tenancies.core.Levels;
import melons.innocent.tenancies.core.Stair;
import melons.innocent.towers.core.Glue;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * A house's frame as it is put up: its ground floor; a post on each line; at each storey's head a beam along the front
 * and the back and a tie beam from front to back on each line; where it has two storeys the floor between them and a
 * stair up through it; and on the tie beams, struts that hold up the purlins its roof's deck is laid on, which run on
 * past the gables. Members that meet are let into each other, as they are joined. The roof's own are timber, whatever
 * the rest is of.
 */
record Carpentry(Roofline line) {

    /** How thick the floor between two storeys is, its joists and all: what a stair's opening is reckoned by. */
    static final double FLOOR = 20;
    /** How big a purlin is, square; how wide a strut is under one, along the slope's way and across it. */
    static final double PURLIN = 14;
    static final double STRUT = 20;
    private static final double THIN = 12;
    /** About how far apart the purlins are, up the slope. */
    private static final double APART = 100;
    /** How far a floor's edge lies behind the posts' outer faces, so the two are not in one plane. */
    private static final double BEHIND = 1.5;
    /** The stair: how wide, how deep a tread, how much floor is left at its head, and at its foot at the least. */
    private static final double STAIR = 90;
    private static final double TREAD = 28;
    private static final double HEAD = 88;
    private static final double FOOT = 20;
    private static final double RAIL = 5;

    private Skeleton skeleton() {
        return line.skeleton();
    }

    private Framed framed() {
        return line.framed();
    }

    Fabric fabric() {
        final List<Panel> boxes = new ArrayList<>();
        final double wide = skeleton().wide();
        final double deep = skeleton().deep();
        boxes.add(new Panel(box(-wide, wide, -new Glue().thick(), 0, -deep, deep), new Cover(
                new Materials.Concrete())));
        new Posts(skeleton(), framed()).standing(0, line.foot()).forEach(post -> boxes.add(new Panel(post,
                framed().cover())));
        for (int level = 1; level < skeleton().levels().size(); level++) {
            final boolean last = level == skeleton().storeys();
            beams(boxes, skeleton().levels().get(level) - (last ? 0 : FLOOR));
            if (!last) {
                floor(boxes);
            }
        }
        final List<Prism> lengths = new ArrayList<>();
        purlins().forEach(at -> lengths.add(purlin(at)));
        for (final double across : skeleton().across()) {
            struts(lengths, new Posts(skeleton(), framed()).across(across));
        }
        return new Fabric(boxes, lengths);
    }

    /** The beams whose tops are at {@code top}: along the front and the back, and tying the two on each line. */
    private void beams(final List<Panel> boxes, final double top) {
        final Posts posts = new Posts(skeleton(), framed());
        final double half = framed().beam() / 2;
        final double low = top - framed().high();
        final double wide = skeleton().wide() - BEHIND;
        final double deep = skeleton().deep() - BEHIND;
        for (final int side : new int[] {-1, 1}) {
            final double z = posts.along(side * skeleton().deep());
            boxes.add(new Panel(box(-wide, wide, low, top, z - half, z + half), framed().cover()));
        }
        for (final double across : skeleton().across()) {
            final double x = posts.across(across);
            boxes.add(new Panel(box(x - half, x + half, low, top, -deep, deep), framed().cover()));
        }
    }

    /** The floor between the two storeys, cut over its stair, and the stair. */
    private void floor(final List<Panel> boxes) {
        final double wide = skeleton().wide() - BEHIND;
        final double deep = skeleton().deep() - BEHIND;
        final double top = skeleton().levels().get(1);
        final Flights flights = flights();
        new Cut().without(box(-wide, wide, top - FLOOR, top, -deep, deep), List.of(flights.hole(0))).forEach(
                piece -> boxes.add(new Panel(piece, framed().cover())));
        flights.works().forEach(work -> boxes.add(new Panel(work.panel().box(), framed().cover())));
    }

    /** The stair up along the left end, from near the back to a landing at the front. */
    Flights flights() {
        final Levels levels = new Levels(skeleton().levels().subList(0, 2));
        final double left = framed().post() - skeleton().wide() + RAIL;
        final double back = framed().post() - skeleton().deep();
        final int treads = new Flights(new Stair.Straight(0, 0, STAIR, TREAD), levels).risers(0) - 1;
        final double from = -back - HEAD - treads * TREAD;
        if (from < back + FOOT) {
            throw new IllegalArgumentException("a house " + 2 * skeleton().deep() + " cm deep has no room for a stair "
                    + treads * TREAD + " cm long");
        }
        return new Flights(new Stair.Straight(left + STAIR / 2, from, STAIR, TREAD), levels);
    }

    /** How far front of the middle each purlin of the front slope between the eaves and the ridge meets the deck. */
    private List<Double> purlins() {
        final int spaces = Math.max(2, (int) Math.round(line.arris() / line.cosine() / APART));
        final List<Double> all = new ArrayList<>();
        for (int purlin = 1; purlin < spaces; purlin++) {
            final double at = line.arris() * purlin / spaces;
            all.add(at);
            all.add(-at);
        }
        all.add(0.0);
        return all;
    }

    /** A purlin that meets the deck {@code along} front of the middle, turned to the slope; the ridge's under both. */
    private Prism purlin(final double along) {
        final double from = -line.wide();
        final double half = PURLIN / 2;
        final double side = Math.signum(along);
        final List<Spot> outline;
        if (side == 0) {
            final double low = line.under(half) - PURLIN;
            outline = List.of(new Spot(from, line.under(0), 0), new Spot(from, line.under(half), half),
                    new Spot(from, low, half), new Spot(from, low, -half), new Spot(from, line.under(half), -half));
        } else {
            final Spot up = new Spot(0, line.sine(), -side * line.cosine());
            final Spot in = new Spot(0, -line.cosine(), -side * line.sine());
            final Spot top = new Spot(from, line.under(along), along);
            outline = List.of(top.minus(up.times(half)), top.plus(up.times(half)), top.plus(up.times(half)).plus(
                    in.times(PURLIN)), top.minus(up.times(half)).plus(in.times(PURLIN)));
        }
        return new Prism(outline, new Spot(2 * line.wide(), 0, 0), timber());
    }

    /** Where, front of the middle, the strut under the purlin that meets the deck at {@code along} stands. */
    private double strut(final double along) {
        return along - Math.signum(along) * PURLIN / 2 * line.sine();
    }

    /** The middles of all the struts on a tie beam, front of the middle, the least first. */
    List<Double> strutted() {
        return purlins().stream().map(this::strut).sorted().toList();
    }

    /** The struts on the tie beam at {@code across}, one under each purlin, up to the deck and round the purlin. */
    private void struts(final List<Prism> lengths, final double across) {
        final Spot swept = new Spot(THIN, 0, 0);
        final double x = across - THIN / 2;
        final double half = STRUT / 2;
        for (final double at : strutted()) {
            final List<Spot> outline = new ArrayList<>(List.of(new Spot(x, line.foot(), at - half),
                    new Spot(x, line.foot(), at + half), new Spot(x, line.under(at + half), at + half)));
            if (at == 0) {
                outline.add(new Spot(x, line.under(0), 0));
            }
            outline.add(new Spot(x, line.under(at - half), at - half));
            lengths.add(new Prism(outline, swept, timber()));
        }
    }

    private Cover timber() {
        return new Cover(new Materials.Timber());
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1));
    }
}
