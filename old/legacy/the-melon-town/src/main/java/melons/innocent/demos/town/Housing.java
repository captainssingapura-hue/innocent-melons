package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The town's housing: the blocks of land between its streets filled with slab and point blocks, in rows across each,
 * as an estate is laid out. A block of land is the ground between two streets each way, set back from their kerbs;
 * the middle column of them is split by the elevated road and kept clear of it. Each row is filled from one end with
 * designs chosen by chance from the town's seed, a slab laid along the row and a point block either way round, until
 * no more fits; the next row comes when the deepest of the last is passed. The same seed is the same town.
 *
 * @param cell    how far across the town is, in centimetres
 * @param roads   its roads
 * @param designs each design, built
 * @param slabs   how many of the designs are slabs, which come first
 * @param seed    the town's seed
 */
record Housing(double cell, Roads roads, List<Design> designs, int slabs, long seed) {

    /** How far a building is kept from a street's kerb or the elevated road, and from the next along or across. */
    private static final double SETBACK = 1_000;
    private static final double BESIDE = 2_500;
    private static final double BEHIND = 3_500;
    /** What a block is called, before its number. */
    private static final String BLOCK = "block ";

    /**
     * One building of the housing: what it is called, which is its own whatever else stands or does not; which design;
     * and where it stands.
     */
    record Block(String name, int design, Built built, Footprint footprint) {
    }

    /** Every building, block of land by block of land. */
    List<Block> blocks() {
        final Random chance = new Random(seed);
        // each design's footprint in its own frame, found once: placed, it is only turned and moved
        final List<Footprint> own = designs.stream()
                .map(design -> new Footprint(new Built(design.structure(), new Vec3(0, 0, 0), 0))).toList();
        final List<Block> blocks = new ArrayList<>();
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
                    // the elevated road runs down the middle: the land either side of it
                    blocks.addAll(filled(new Footprint(x0, -clear, z0, z1), chance, own));
                    blocks.addAll(filled(new Footprint(clear, x1, z0, z1), chance, own));
                } else {
                    blocks.addAll(filled(new Footprint(x0, x1, z0, z1), chance, own));
                }
            }
        }
        return numbered(blocks);
    }

    /**
     * Each of {@code blocks} given its number, counted from one in the order they were laid out, and those left out
     * that stand on a plot kept clear for something else: so a building keeps its number whatever is cleared.
     */
    private List<Block> numbered(final List<Block> blocks) {
        final List<Footprint> plots = roads.plots().stream().map(plot -> new Footprint(plot.across() - plot.half(),
                plot.across() + plot.half(), plot.along() - plot.half(), plot.along() + plot.half())).toList();
        final List<Block> standing = new ArrayList<>();
        for (int block = 0; block < blocks.size(); block++) {
            final Block laid = blocks.get(block);
            if (plots.stream().noneMatch(plot -> laid.footprint().meets(plot, 0))) {
                standing.add(new Block(BLOCK + (block + 1), laid.design(), laid.built(), laid.footprint()));
            }
        }
        return standing;
    }

    /** A block of land filled in rows, each from its near end, until nothing more fits. */
    private List<Block> filled(final Footprint land, final Random chance, final List<Footprint> footprints) {
        final List<Block> blocks = new ArrayList<>();
        double along = land.along0();
        while (along < land.along1()) {
            double across = land.across0();
            double deepest = 0;
            for (int tried = 0; tried < designs.size() * 2 && across < land.across1(); tried++) {
                final int design = chance.nextInt(designs.size());
                final double turned = design < slabs ? lengthways(footprints.get(design)) + 180 * chance.nextInt(2)
                        : 90 * chance.nextInt(4);
                final Footprint own = footprints.get(design).placed(new Built(
                        designs.get(design).structure(), new Vec3(0, 0, 0), turned).placed());
                final Footprint there = own.moved(across - own.across0(), along - own.along0());
                if (there.across1() > land.across1() || there.along1() > land.along1()) {
                    continue;
                }
                blocks.add(new Block("", design, new Built(designs.get(design).structure(),
                        new Vec3(across - own.across0(), 0, along - own.along0()), turned), there));
                across = there.across1() + BESIDE;
                deepest = Math.max(deepest, there.deep());
            }
            if (deepest == 0) {
                break;
            }
            along += deepest + BEHIND;
        }
        return blocks;
    }

    /** How far a slab is turned to lie along a row: none, where it already lies so, else a quarter turn. */
    private double lengthways(final Footprint own) {
        return own.wide() >= own.deep() ? 0 : 90;
    }
}
