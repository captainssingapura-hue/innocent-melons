package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Buildings of any size laid out on the land between a town's streets: the small ones together in one quarter, close as
 * in a village, and the large ones shared out among all the others, in rows, each to stand once; and blocks of flats
 * wherever one still fits. A row is as deep as the deepest in it. The same seed is the same town.
 *
 * @param cell    how far across the town is, in centimetres
 * @param roads   its roads
 * @param designs each design: first those that stand once, and then the flats
 * @param once    how many stand once
 * @param seed    the town's seed
 */
record Quarters(double cell, Roads roads, List<Design> designs, int once, long seed) {

    /** How far a building is kept from a street's kerb or the elevated road, and from a plot kept clear. */
    private static final double SETBACK = 1_000;
    /** How far from the next along a row, and how far a row is from the next: among large ones, and among small. */
    private static final double BESIDE = 1_500;
    private static final double BEHIND = 2_000;
    private static final double CLOSE = 700;
    /** A building that reaches no further than this any way is a small one. */
    private static final double SMALL = 3_000;
    /** How much further along a place is looked for, where one is taken. */
    private static final double ALONG = 500;

    /**
     * A building that is yet to be stood: its design, and its footprint in its own frame.
     *
     * @param design which
     * @param own    its footprint
     * @param high   how high it is
     */
    private record Yet(int design, Footprint own, double high) {

        boolean small() {
            return Math.max(Math.max(own.wide(), own.deep()), high) <= SMALL;
        }
    }

    /** Every building, quarter by quarter. */
    List<Housing.Block> blocks() {
        final Random chance = new Random(seed);
        final List<Yet> all = IntStream.range(0, designs.size()).mapToObj(design -> new Yet(design, new Footprint(
                designs.get(design).structure()), high(design))).toList();
        final List<Yet> small = new ArrayList<>(all.subList(0, once).stream().filter(Yet::small)
                .toList());
        final List<Yet> large = new ArrayList<>(all.subList(0, once).stream().filter(one -> !one.small())
                .toList());
        Collections.shuffle(small, chance);
        Collections.shuffle(large, chance);
        final List<Yet> flats = all.subList(once, all.size());
        final List<Footprint> lands = lands();
        final List<Footprint> clear = roads.plots().stream().map(plot -> new Footprint(plot.across() - plot.half(),
                plot.across() + plot.half(), plot.along() - plot.half(), plot.along() + plot.half())).toList();
        // the small ones first on the first land, and what is left of it is land like any other
        final Footprint first = lands.getFirst();
        final List<Housing.Block> blocks = new ArrayList<>(new Rows(first, clear, chance, CLOSE, CLOSE).filled(small,
                small.size(), List.of()));
        large.addAll(small);
        lands.set(0, new Footprint(first.across0(), first.across1(), blocks.stream().mapToDouble(block ->
                block.footprint().along1()).max().orElse(first.along0() - BEHIND) + BEHIND, first.along1()));
        for (int land = 0; land < lands.size(); land++) {
            // as many as there are left to each quarter left, so that the last has its share, and flats between
            final int share = (int) Math.ceil(large.size() / (double) (lands.size() - land));
            blocks.addAll(new Rows(lands.get(land), clear, chance, BESIDE, BEHIND).filled(large, share, flats));
        }
        if (!large.isEmpty()) {
            throw new IllegalStateException("no room in the town for " + large.stream().map(one ->
                    designs.get(one.design()).name()).toList());
        }
        return named(blocks);
    }

    private double high(final int design) {
        return designs.get(design).structure().solids().stream().flatMap(solid -> solid.corners().stream())
                .mapToDouble(Point::up).max().orElse(0);
    }

    /** Those that stand once called by their own names, and the flats by a number. */
    private List<Housing.Block> named(final List<Housing.Block> blocks) {
        final List<Housing.Block> named = new ArrayList<>();
        int flats = 0;
        for (final Housing.Block block : blocks) {
            final String name = block.design() < once ? designs.get(block.design()).name() : "block " + ++flats;
            named.add(new Housing.Block(name, block.design(), block.built(), block.footprint()));
        }
        return named;
    }

    /** The land between the streets, set back from them, the middle of it on either side of the elevated road. */
    private List<Footprint> lands() {
        final List<Footprint> lands = new ArrayList<>();
        final List<Double> lines = roads.lines();
        final double side = roads.street() / 2 + SETBACK;
        final double clear = roads.elevated() + SETBACK;
        for (int across = 0; across + 1 < lines.size(); across++) {
            for (int along = 0; along + 1 < lines.size(); along++) {
                final double x0 = lines.get(across) + side;
                final double x1 = lines.get(across + 1) - side;
                final double z0 = lines.get(along) + side;
                final double z1 = lines.get(along + 1) - side;
                if (x0 < 0 && x1 > 0) {
                    lands.add(new Footprint(x0, -clear, z0, z1));
                    lands.add(new Footprint(clear, x1, z0, z1));
                } else {
                    lands.add(new Footprint(x0, x1, z0, z1));
                }
            }
        }
        return lands;
    }

    /**
     * One quarter, filled row by row.
     *
     * @param land   its land
     * @param clear  what is kept clear of buildings
     * @param chance the town's chances
     * @param beside how far from one building to the next in a row
     * @param behind how far from one row to the next
     */
    private final class Rows {

        private final Footprint land;
        private final List<Footprint> clear;
        private final Random chance;
        private final double beside;
        private final double behind;

        private Rows(final Footprint land, final List<Footprint> clear, final Random chance, final double beside,
                     final double behind) {
            this.land = land;
            this.clear = clear;
            this.chance = chance;
            this.beside = beside;
            this.behind = behind;
        }

        /** So many of {@code yet} as {@code share}, each taken from it as stood, and {@code flats} where one fits. */
        private List<Housing.Block> filled(final List<Yet> yet, final int share, final List<Yet> flats) {
            final List<Housing.Block> stood = new ArrayList<>();
            final Deque<Integer> left = new ArrayDeque<>(List.of(share));
            double along = land.along0();
            while (along < land.along1()) {
                double across = land.across0();
                double deepest = 0;
                while (across < land.across1()) {
                    final Optional<Housing.Block> next = next(yet, left, flats, across, along);
                    if (next.isEmpty()) {
                        across += ALONG;
                        continue;
                    }
                    stood.add(next.get());
                    across = next.get().footprint().across1() + beside;
                    deepest = Math.max(deepest, next.get().footprint().deep());
                }
                along += deepest == 0 ? ALONG : deepest + behind;
            }
            return stood;
        }

        private Optional<Housing.Block> next(final List<Yet> yet, final Deque<Integer> left, final List<Yet> flats,
                                             final double across, final double along) {
            for (int at = 0; left.peek() > 0 && at < yet.size(); at++) {
                final Optional<Housing.Block> there = stood(yet.get(at), across, along);
                if (there.isPresent()) {
                    yet.remove(at);
                    left.push(left.pop() - 1);
                    return there;
                }
            }
            return flats.isEmpty() || left.peek() > 0 ? Optional.empty()
                    : stood(flats.get(chance.nextInt(flats.size())), across, along);
        }

        /** {@code one} with its corner there, turned one of the ways that fit, or nothing where none does. */
        private Optional<Housing.Block> stood(final Yet one, final double across, final double along) {
            final int first = chance.nextInt(4);
            for (int quarter = 0; quarter < 4; quarter++) {
                final double turned = 90 * ((first + quarter) % 4);
                final Footprint own = one.own().placed(new Built(designs.get(one.design()).structure(),
                        new Vec3(0, 0, 0), turned).placed());
                final Footprint there = own.moved(across - own.across0(), along - own.along0());
                if (there.across1() <= land.across1() && there.along1() <= land.along1()
                        && clear.stream().noneMatch(plot -> there.meets(plot, SETBACK))) {
                    return Optional.of(new Housing.Block("", one.design(), new Built(designs.get(one.design())
                            .structure(), new Vec3(across - own.across0(), 0, along - own.along0()), turned), there));
                }
            }
            return Optional.empty();
        }
    }
}
