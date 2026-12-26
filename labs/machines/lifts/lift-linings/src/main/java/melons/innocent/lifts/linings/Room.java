package melons.innocent.lifts.linings;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.lifts.spec.Finish;
import melons.innocent.lifts.spec.Lining;

import java.util.ArrayList;
import java.util.List;

/**
 * What is put up inside a car: its panels, its bars, what is set in its back wall and its lamps.
 *
 * @param inside the room between the car's walls, its floor and its ceiling, in the car's frame
 * @param lining what it is lined with
 */
record Room(Bounds inside, Lining lining) {

    /** How thick a panel is, and whatever is set in the wall on one, and a lamp. */
    private static final double PANEL = 1.2;
    private static final double SET = 0.4;
    private static final double LAMP = 0.8;
    /** How far a bar is from the panels, how thick it is, and how far it stops short of the wall's ends. */
    private static final double OFF = 3.5;
    private static final double THICK = 2.5;
    private static final double SHORT = 8;
    /** What is set in the back wall: how much of its width it takes, and how far from the bars and the ceiling. */
    private static final double SHARE = 0.6;
    private static final double OVER = 12;
    private static final double LOW = 80;

    /**
     * One wall from within.
     *
     * @param from    where it begins, along itself
     * @param to      and ends
     * @param surface where its face is
     * @param inward  which way the room is from it, one or less one
     * @param side    whether it runs from back to front, as the two at the sides do
     */
    private record Wall(double from, double to, double surface, int inward, boolean side) {

        /** A box on it: so far along it, so high, and from so far to so far out of it. */
        Bounds at(final double left, final double right, final double low, final double high, final double off,
                  final double out) {
            final double one = Math.min(surface + inward * off, surface + inward * out);
            final double other = Math.max(surface + inward * off, surface + inward * out);
            return side ? new Bounds(new Spot(one, low, left), new Spot(other, high, right))
                    : new Bounds(new Spot(left, low, one), new Spot(right, high, other));
        }
    }

    private Wall back() {
        return new Wall(inside.least().across(), inside.most().across(), inside.least().along(), 1, false);
    }

    private List<Wall> walls() {
        // the two sides begin where the back's panels end
        final double behind = inside.least().along() + PANEL;
        return List.of(back(), new Wall(behind, inside.most().along(), inside.least().across(), 1, true),
                new Wall(behind, inside.most().along(), inside.most().across(), -1, true));
    }

    /** All of it, each with the car. */
    List<Facing> facings(final List<String> car) {
        final List<Facing> all = new ArrayList<>();
        for (final Wall wall : walls()) {
            panels(car, wall, all);
            lining.bars().ifPresent(bars -> bars(car, wall, bars, all));
        }
        lining.mirror().ifPresent(mirror -> all.add(set(car, mirror)));
        lamps(car, all);
        return all;
    }

    private void panels(final List<String> car, final Wall wall, final List<Facing> all) {
        final Lining.Walls said = lining.walls();
        final int many = Math.max(1, (int) Math.round((wall.to() - wall.from()) / said.panel()));
        final double each = (wall.to() - wall.from()) / many;
        final double half = said.between() / 2;
        double low = 0;
        for (int at = 0; at < said.courses().size() && low < inside.most().up(); at++) {
            final double high = at == said.courses().size() - 1 ? inside.most().up()
                    : Math.min(said.courses().get(at).top(), inside.most().up());
            for (int panel = 0; panel < many; panel++) {
                all.add(new Facing(car, said.courses().get(at).of(), wall.at(wall.from() + panel * each + half,
                        wall.from() + (panel + 1) * each - half, low + half, high - half, 0, PANEL)));
            }
            low = high;
        }
    }

    private void bars(final List<String> car, final Wall wall, final Lining.Bars bars, final List<Facing> all) {
        for (final double high : bars.high()) {
            final double low = high - bars.broad() / 2;
            final double top = high + bars.broad() / 2;
            all.add(new Facing(car, bars.of(), wall.at(wall.from() + SHORT, wall.to() - SHORT, low, top, PANEL + OFF,
                    PANEL + OFF + THICK)));
            // what holds it, near each end
            for (final double at : new double[] {wall.from() + 2 * SHORT, wall.to() - 2 * SHORT - THICK}) {
                all.add(new Facing(car, lining.walls().behind(), wall.at(at, at + THICK, high - THICK / 2,
                        high + THICK / 2, PANEL, PANEL + OFF)));
            }
        }
    }

    private Facing set(final List<String> car, final Finish mirror) {
        final Wall back = back();
        final double middle = (back.from() + back.to()) / 2;
        final double half = (back.to() - back.from()) * SHARE / 2;
        final double low = lining.bars().map(bars -> bars.high().getLast() + bars.broad() / 2).orElse(LOW) + OVER;
        return new Facing(car, mirror, back.at(middle - half, middle + half, low, inside.most().up() - OVER, PANEL,
                PANEL + SET));
    }

    private void lamps(final List<String> car, final List<Facing> all) {
        final Lining.Overhead said = lining.overhead();
        final Spot size = inside.most().minus(inside.least());
        final double wide = size.across() / said.across();
        final double deep = size.along() / said.along();
        final double top = inside.most().up();
        for (int across = 0; across < said.across(); across++) {
            for (int along = 0; along < said.along(); along++) {
                final double x = inside.least().across() + (across + 0.5) * wide;
                final double z = inside.least().along() + (along + 0.5) * deep;
                all.add(new Facing(car, said.lamp(), new Bounds(new Spot(x - wide * said.wide() / 2, top - LAMP,
                        z - deep * said.deep() / 2), new Spot(x + wide * said.wide() / 2, top,
                        z + deep * said.deep() / 2))));
            }
        }
    }
}
