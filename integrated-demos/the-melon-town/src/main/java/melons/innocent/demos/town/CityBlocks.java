package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Buildings on a grid of blocks all of a size: a large one has a block to itself and stands in its middle, small ones
 * share one, a few together, with others about as high as they are; and one that is longer than a block has two, with
 * no street between them built over. Blocks that are left have flats. The same seed is the same town.
 *
 * @param grid    the streets
 * @param designs each design: first those that stand once, and then the flats
 * @param once    how many stand once
 * @param seed    the town's seed
 */
record CityBlocks(Grid grid, List<Design> designs, int once, long seed) {

    /** How far a building is kept from its block's edge, at least. */
    private static final double EDGE = 300;
    /**
     * One no larger than this any way shares a block, so many on it; and more of those that are no larger than a hut.
     */
    private static final double SMALL = 4_200;
    private static final int TOGETHER = 4;
    private static final double HUT = 2_500;
    static final int HUTS = 6;

    /** A building that is yet to be stood: its design, its footprint in its own frame, and how high it is. */
    private record Yet(int design, Footprint own, double high) {

        double longest() {
            return Math.max(own.wide(), own.deep());
        }
    }

    /** Every building, block by block. */
    List<Housing.Block> blocks() {
        final Random chance = new Random(seed);
        final List<Yet> all = IntStream.range(0, designs.size()).mapToObj(design -> new Yet(design, new Footprint(
                designs.get(design).structure()), high(design))).toList();
        final List<List<Yet>> groups = new ArrayList<>(all.subList(0, once).stream()
                .filter(one -> one.longest() > SMALL)
                .map(List::of).toList());
        final List<Yet> small = all.subList(0, once).stream().filter(one -> one.longest() <= SMALL)
                .sorted(Comparator.comparingDouble(Yet::high)).toList();
        groups.addAll(together(small.stream().filter(one -> one.longest() <= HUT).toList(), HUTS));
        groups.addAll(together(small.stream().filter(one -> one.longest() > HUT).toList(), TOGETHER));
        final List<Grid.Spot> spots = new ArrayList<>();
        for (int across = 0; across < grid.many(); across++) {
            for (int along = 0; along < grid.many(); along++) {
                if (!grid.park(new Grid.Spot(across, along))) {
                    spots.add(new Grid.Spot(across, along));
                }
            }
        }
        if (groups.size() > spots.size()) {
            throw new IllegalStateException(groups.size() + " blocks of buildings, and " + spots.size() + " blocks");
        }
        Collections.shuffle(spots, chance);
        final List<Yet> flats = all.subList(once, all.size()).stream().filter(one -> one.longest() <= Grid.BLOCK
                - 2 * EDGE).toList();
        final List<Housing.Block> blocks = new ArrayList<>();
        final Deque<List<Yet>> left = new ArrayDeque<>(groups);
        int numbered = 0;
        for (final Grid.Spot spot : spots) {
            if (!left.isEmpty()) {
                blocks.addAll(stood(left.pop(), spot, chance, 0));
            } else {
                final Yet one = flats.get(chance.nextInt(flats.size()));
                final List<Housing.Block> stood = stood(Collections.nCopies(one.longest() <= SMALL ? TOGETHER : 2, one),
                        spot, chance, numbered);
                numbered += stood.size();
                blocks.addAll(stood);
            }
        }
        return blocks;
    }

    private double high(final int design) {
        return designs.get(design).structure().solids().stream().flatMap(solid -> solid.corners().stream())
                .mapToDouble(Point::up).max().orElse(0);
    }

    private List<List<Yet>> together(final List<Yet> small, final int many) {
        final List<List<Yet>> groups = new ArrayList<>();
        for (int from = 0; from < small.size(); from += many) {
            groups.add(small.subList(from, Math.min(small.size(), from + many)));
        }
        return groups;
    }

    /**
     * {@code group} on the block at {@code spot}: one in its middle; more, each in the middle of its own share of it.
     * Flats are numbered on from {@code numbered}; others are called what they are.
     */
    private List<Housing.Block> stood(final List<Yet> group, final Grid.Spot spot, final Random chance,
                                      final int numbered) {
        final int wide = group.size() > TOGETHER ? 3 : group.size() > 2 ? 2 : 1;
        final int deep = group.size() > 1 ? 2 : 1;
        final List<Housing.Block> stood = new ArrayList<>();
        for (int at = 0; at < group.size(); at++) {
            final Yet one = group.get(at);
            final boolean slim = wide == 1 && deep == 2;
            // two to a block lie along it, side by side; any other is turned any way that a quarter turn has it
            final double turned = slim ? (one.own().wide() >= one.own().deep() ? 0 : 90) + 180 * chance.nextInt(2)
                    : 90 * chance.nextInt(4);
            final Footprint own = one.own().placed(new Built(designs.get(one.design()).structure(), new Vec3(0, 0, 0),
                    turned).placed());
            final double across = grid.middle(spot.across()) + share(at % wide, wide)
                    - (own.across0() + own.across1()) / 2;
            final double along = grid.middle(spot.along()) + share(at / wide, deep)
                    - (own.along0() + own.along1()) / 2;
            final boolean flat = one.design() >= once;
            stood.add(new Housing.Block(flat ? "block " + (numbered + at + 1) : designs.get(one.design()).name(),
                    one.design(), new Built(designs.get(one.design()).structure(), new Vec3(across, Grid.PAVEMENT + 2,
                    along), turned), own.moved(across, along)));
        }
        return stood;
    }

    /** How far the middle of the {@code at}th of {@code many} even shares of a block is from the block's. */
    private double share(final int at, final int many) {
        return ((at + 0.5) / many - 0.5) * Grid.BLOCK;
    }
}
