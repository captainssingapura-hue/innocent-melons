package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Signs;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The standard fast-food restaurant, of one level or two, let in any room wide enough: glazed across its front with
 * its way in in the middle under its board; where it has two levels, its own straight stair along its left side,
 * rising from 2.5 m behind its front, so the middle of its ground floor is open; its counter on the right of its
 * ground floor, half way back, and the partition that shuts its kitchen off behind it; and as many tables as there is
 * clear room for, upstairs where it has an upstairs, else before its counter. Every place is said from its room's
 * sides, face and back, and nothing is put where its building keeps anything.
 *
 * @param board its board: its name and colour
 */
public record FastFood(Signs.Board board) implements Standard {

    /** How far its stair's middle is from its room's left, how wide, each tread, and how far behind its front. */
    private static final double SIDE = 90;
    private static final double WIDE = 120;
    private static final double TREAD = 28;
    private static final double FOOT = 250;
    /** How near its front its stair's foot may come at the most. */
    private static final double NEAREST = 100;
    /** How much floor it leaves past its stair's head, and how wide a way it keeps beside its stair. */
    private static final double LANDING = 120;
    private static final double BESIDE = 100;
    /** How wide its way in is, how high its fascia begins, and the least room under the floor over it. */
    private static final double DOOR = 140;
    private static final double HEAD = 300;
    private static final double OVER = 60;
    /** How wide a room it wants at the least, of one level and of two. */
    private static final double ONE = 400;
    private static final double TWO = 500;
    /** Its counter: how long at most, at least, how deep and high, and how far it keeps from its room's right. */
    private static final double LONG = 500;
    private static final double SHORT = 150;
    private static final double COUNTER = 60;
    private static final double HIGH = 105;
    private static final double KEEP = 100;
    /** How far a counter keeps from a wall that stands in its way. */
    private static final double GAP = 20;
    /** How far behind its counter its kitchen's partition stands, and how thick that is. */
    private static final double KITCHEN = 200;
    private static final double THIN = 12;
    /** How far apart tables are set across and along, how much room one takes each way, and how many at most. */
    private static final double APART = 180;
    private static final double ROW = 250;
    private static final double TABLE = 65;
    private static final double SEATS = 110;
    private static final int MOST = 12;

    @Override
    public String said() {
        return "the standard fast-food restaurant " + board.name();
    }

    @Override
    public List<String> problems(final Room room, final Kept kept, final Levels levels) {
        final Layout layout = new Layout(room, kept, levels);
        final int count = levels.tops().size();
        if (count > 2) {
            return List.of("a fast-food restaurant is of one level or two, and this room is of " + count);
        }
        final List<String> problems = new ArrayList<>(layout.narrow("a fast-food restaurant of " + count
                + (count == 1 ? " level" : " levels"), count == 1 ? ONE : TWO));
        if (!problems.isEmpty()) {
            return problems;
        }
        stair(layout).ifPresent(stair -> {
            final Flights flights = new Flights(stair, levels);
            if (stair.along() + (flights.risers(0) - 1) * TREAD + LANDING > layout.back()) {
                problems.add(String.format("its stair wants a room %.1f m deep at the least, and this one is %.1f m",
                        (NEAREST + (flights.risers(0) - 1) * TREAD + LANDING) / 100, layout.deep() / 100));
            }
        });
        if (problems.isEmpty() && counter(layout).isEmpty()) {
            problems.add("there is nowhere on its ground floor for its counter clear of what is kept");
        }
        if (problems.isEmpty() && tables(layout).isEmpty()) {
            problems.add("there is no room clear of what is kept for a single table");
        }
        return problems;
    }

    @Override
    public Map<Attribute, ValueObject> given(final Tenancy kind, final Room room, final Kept kept,
                                             final Levels levels) {
        final List<String> problems = problems(room, kept, levels);
        if (!problems.isEmpty()) {
            throw new IllegalArgumentException(said() + " cannot be had there: " + String.join("; ", problems));
        }
        final Layout layout = new Layout(room, kept, levels);
        final Bounds counter = counter(layout).orElseThrow();
        return Map.of(kind.room(), room, kind.kept(), kept, kind.levels(), levels, kind.front(),
                new Front.Glazed(DOOR, (layout.x0() + layout.x1()) / 2, Math.min(HEAD, layout.over(0) - OVER)),
                kind.stair(), stair(layout).<Stair>map(stair -> stair).orElse(new Stair.None()), kind.sign(), board,
                kind.fitout(), new Fitout.Eatery(counter, kitchen(layout, counter), tables(layout)));
    }

    /**
     * Its stair, where it has two levels: along its left side, from so far behind its front, or less where its room is
     * too shallow for that and the floor it leaves at the stair's head; but never nearer its front than it may be.
     */
    Optional<Stair.Straight> stair(final Layout layout) {
        if (layout.levels().tops().size() < 2) {
            return Optional.empty();
        }
        final double run = (new Flights(new Stair.Straight(0, 0, WIDE, TREAD), layout.levels()).risers(0) - 1)
                * TREAD;
        final double foot = Math.max(NEAREST, Math.min(FOOT, layout.deep() - run - LANDING));
        return Optional.of(new Stair.Straight(layout.x0() + SIDE, layout.face() + foot, WIDE, TREAD));
    }

    /** Where its stair and the rails round it stand on its ground floor, and the way kept beside it. */
    private List<Bounds> stairway(final Layout layout) {
        return stair(layout).map(stair -> List.of(layout.box(layout.x0(), stair.across() + WIDE / 2 + BESIDE, 0,
                layout.over(0), stair.along(), stair.along() + (new Flights(stair, layout.levels()).risers(0) - 1)
                        * TREAD))).orElse(List.of());
    }

    /**
     * Its counter: on the right of its ground floor, half way back, as long as the clear room there lets it be up to
     * the most it is, in the rightmost stretch clear of what is kept; set further back while there is none.
     */
    private Optional<Bounds> counter(final Layout layout) {
        final double from = stair(layout).map(stair -> stair.across() + WIDE / 2 + BESIDE).orElse(layout.x0())
                + BESIDE;
        final double to = layout.x1() - KEEP;
        final double low = layout.levels().tops().getFirst();
        for (double along = layout.face() + 0.45 * layout.deep(); along + COUNTER + KITCHEN + THIN < layout.back();
             along += 40) {
            final double at = along;
            final Optional<Bounds> stretch = layout.without(layout.box(from, to, low, low + HIGH, along,
                    along + COUNTER)).stream().filter(piece -> piece.least().along() <= at + 1e-6
                    && piece.most().along() >= at + COUNTER - 1e-6 && piece.most().up() >= low + HIGH - 1e-6
                    && piece.most().across() - piece.least().across() >= SHORT + 2 * BESIDE / 5)
                    .max(java.util.Comparator.comparingDouble(piece -> piece.most().across()));
            if (stretch.isPresent()) {
                final double right = stretch.get().most().across() - (stretch.get().most().across() < to ? GAP : 0);
                final double left = Math.max(stretch.get().least().across() + GAP, right - LONG);
                return Optional.of(layout.box(left, right, low, low + HIGH, along, along + COUNTER));
            }
        }
        return Optional.empty();
    }

    /** The partition behind its counter that shuts its kitchen off, in pieces round what is kept. */
    private List<Bounds> kitchen(final Layout layout, final Bounds counter) {
        final double along = counter.most().along() + KITCHEN;
        return layout.without(layout.box(counter.least().across() - KEEP / 2, layout.x1() - Sides.THICK,
                layout.levels().tops().getFirst(), layout.over(0), along, along + THIN));
    }

    /** Where its tables stand: upstairs where it has one, clear of the hole over its stair; else before its counter. */
    private List<Spot> tables(final Layout layout) {
        final int top = layout.levels().tops().size() - 1;
        final double floor = layout.levels().tops().get(top);
        final List<Bounds> others = new ArrayList<>();
        stair(layout).ifPresent(stair -> {
            final Bounds hole = layout.grown(new Flights(stair, layout.levels()).hole(0), SEATS / 2);
            others.add(layout.box(hole.least().across(), hole.most().across(), floor, floor + HIGH,
                    hole.least().along(), hole.most().along()));
        });
        if (top == 0) {
            counter(layout).ifPresent(counter -> others.add(layout.box(counter.least().across() - KEEP,
                    layout.x1(), floor, floor + HIGH, counter.least().along() - KEEP, layout.back())));
        }
        final List<Spot> all = new ArrayList<>();
        for (double along = layout.face() + FOOT; along + SEATS <= layout.back() && all.size() < MOST;
             along += ROW) {
            for (double across = layout.x0() + Sides.THICK + TABLE; across + TABLE <= layout.x1() - Sides.THICK
                    && all.size() < MOST; across += APART) {
                final Bounds takes = layout.box(across - TABLE, across + TABLE, floor, floor + HIGH,
                        along - SEATS, along + SEATS);
                if (layout.clear(takes, others)) {
                    all.add(new Spot(across, floor, along));
                }
            }
        }
        return all;
    }
}
