package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The shape of a square of natural land, said sparsely, all in centimetres: level where height is nothing, but for a
 * plateau over one corner, a basin in the corner opposite, and a river's valley cut from the plateau down its scarp
 * and on across the level ground into the basin. One function says how high the land is at any spot; no tile and no
 * grid is in it. The map's middle is where across and along are nothing; the plateau's corner is where both are most.
 *
 * @param side       how far the map reaches from edge to edge, across
 * @param deep       how far it reaches from edge to edge, along: as far as across, for a square
 * @param tile       how large a tile of it is, each way and high
 * @param apart      how far apart the points of a tile's surface are
 * @param high       how high the plateau is
 * @param reach      how far from its corner the plateau's top reaches
 * @param scarp      how far its edge takes to fall to the level ground
 * @param basinOut   how far from the opposite corner the basin reaches
 * @param basinDeep  how deep the basin is at that corner
 * @param valleyWide how far each side of its middle line the valley is cut
 * @param valleyHead how far inside the plateau's edge the valley begins
 * @param soft       how deep the soft ground is over the solid layer, everywhere
 * @param pads       what is cut into it for things to stand on
 * @param heights    its shape had from elsewhere, in place of all the figures of plateau, basin and valley
 * @param grown      how many times as large its blocks are as its tiles: one, for the land as it is
 */
public record Relief(double side, double deep, double tile, double apart, double high, double reach, double scarp,
                     double basinOut, double basinDeep, double valleyWide, double valleyHead, double soft,
                     List<Dug> pads, Optional<Heights> heights, int grown) implements Scalar {

    public Relief {
        // found by where they are; kept as they are by a land that is this one in other tiles
        pads = pads instanceof Cuts cuts ? cuts : new Cuts(pads);
    }

    /**
     * The usual: 3.2 km square in tiles of 200 m, a plateau 400 m up, a basin 90 m deep and 1.3 km out, and a valley
     * cut 1.2 km back into the plateau, coming down one in three to the foot of the scarp and from there gently, some
     * 3 km, to the basin's deepest.
     */
    public Relief() {
        this(320_000, 320_000, 20_000, 1_000, 40_000, 110_000, 30_000, 130_000, 9_000, 12_000, 90_000, 800,
                List.of(), Optional.empty(), 1);
    }

    /** A land whose shape is heights had from elsewhere: so far across and along, in tiles and points so large. */
    public Relief(final Heights heights, final double side, final double deep, final double tile,
                  final double apart) {
        this(side, deep, tile, apart, 0, 0, 1, 1, 0, 1, 0, 800, List.of(), Optional.of(heights), 1);
    }

    /** What covers the land where it is so high and faces so much upward: grass where gentle, rock where steep. */
    public Ground cover(final double high, final double upward) {
        return ofItsRock(heights.map(had -> had.cover(high, upward)).orElse(upward >= GENTLE ? Ground.GRASS
                : Ground.ROCK));
    }

    /** What covers the land at a spot of it, so far across and along: as its heights say of the very spot. */
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return heights.map(had -> ofItsRock(had.cover(across, along, high, upward))).orElseGet(() -> cover(high,
                upward));
    }

    /** What lies under the trees of a wood at a spot, as its heights say. */
    public Ground beneath(final double across, final double along, final double high, final double upward) {
        return heights.map(had -> had.beneath(across, along, high, upward)).orElse(Ground.FOREST);
    }

    /** {@code covers} as it is of the rock the land is of. */
    public Ground ofItsRock(final Ground covers) {
        return heights.map(had -> had.ofItsRock(covers)).orElse(covers);
    }

    /** How much upward the land faces at least, to be gentle enough for grass. */
    private static final double GENTLE = 0.8;

    private double bell(final double share) {
        return share >= 1 ? 0 : 0.5 * (1 + Math.cos(Math.PI * share));
    }

    /**
     * This land in blocks {@code times} as large each way and high, the points of their surfaces as many times as
     * far apart: the same shape in fewer, coarser blocks, as it is had from far off. A block has as many points as a
     * tile has, and its points are among the tiles' own, so the two agree wherever both have one.
     */
    public Relief blocks(final int times) {
        return new Relief(side, deep, tile * times, apart * times, high, reach, scarp, basinOut, basinDeep, valleyWide,
                valleyHead, soft, pads, heights, grown * times);
    }

    /**
     * How far down the land's cut face goes at the map's edge: a tile of the land as it is, however large a block, and
     * more than a skirt.
     */
    public double rim() {
        return Math.max(tile / grown, skirt() * 1.01);
    }

    /** How high the land's level foot is, where it is a block that has one ({@link Heights#foot}). */
    public Optional<Double> foot() {
        return heights.flatMap(Heights::foot);
    }

    /**
     * How far down a skirt hangs from each edge of a tile's surface: a face straight down, seen only where a tile
     * meets one looked at more coarsely and the two edges part.
     */
    public double skirt() {
        return 0.35 * tile;
    }

    /** This land with {@code more} dug in it besides. */
    public Relief with(final List<Dug> more) {
        final List<Dug> all = new ArrayList<>(pads);
        all.addAll(more);
        return dug(all);
    }

    /** The same land, its heights {@code other}: whoever has them the same shape has it covered otherwise. */
    public Relief having(final Heights other) {
        return new Relief(side, deep, tile, apart, high, reach, scarp, basinOut, basinDeep, valleyWide, valleyHead,
                soft, pads, Optional.of(other), grown);
    }

    /** This land for whoever asks only about what is over or under a box: with nothing dug in it elsewhere. */
    public Relief near(final Bounds box) {
        return dug(pads.stream().filter(pad -> pad.over(box)).toList());
    }

    /** This land with {@code all} dug in it, and nothing else. */
    public Relief dug(final List<Dug> all) {
        return new Relief(side, deep, tile, apart, high, reach, scarp, basinOut, basinDeep, valleyWide, valleyHead,
                soft, all, heights, grown);
    }

    /**
     * How high the land as nature left it is made at a spot: straight from point to point of its surface, as it is
     * drawn and walked on.
     */
    public double made(final double across, final double along) {
        // as finely as it is made: its own points, or as many halvings finer as its heights say
        final double step = heights.map(had -> had.apart(apart)).orElse(apart);
        final double column = Math.clamp(Math.floor((across + side / 2) / step), 0, Math.rint(side / step) - 1);
        final double row = Math.clamp(Math.floor((along + deep / 2) / step), 0, Math.rint(deep / step) - 1);
        final double x = column * step - side / 2;
        final double z = row * step - deep / 2;
        final double s = Math.clamp((across - x) / step, 0, 1);
        final double t = Math.clamp((along - z) / step, 0, 1);
        final double first = natural(x, z);
        final double opposite = natural(x + step, z + step);
        if (s >= t) {
            final double beside = natural(x + step, z);
            return first + s * (beside - first) + t * (opposite - beside);
        }
        final double beyond = natural(x, z + step);
        return first + s * (opposite - beyond) + t * (beyond - first);
    }

    /**
     * Which way the land as nature left it faces at a spot, where its heights know that of themselves; else nothing,
     * and it is reckoned from the points round the spot as it always was.
     */
    public Optional<Spot> faces(final double across, final double along) {
        return heights.flatMap(had -> had.faces(across, along));
    }

    /**
     * How many halvings finer than its own points the land is drawn near the eye and walked on: nothing, unless its
     * heights are made smooth and finer.
     */
    public int fine() {
        return heights.map(had -> (int) Math.round(Math.log(apart / had.apart(apart)) / Math.log(2))).orElse(0);
    }

    /**
     * This land in tiles {@code halvings} times halved each way and high, the points of their surfaces as many times
     * nearer: the same shape had more finely, a tile having as many points as one of the land's own.
     */
    public Relief finer(final int halvings) {
        final double times = 1 << halvings;
        return new Relief(side, deep, tile / times, apart / times, high, reach, scarp, basinOut, basinDeep, valleyWide,
                valleyHead, soft, pads, heights, grown);
    }

    /** How high the land is at the spot so far across and along, with whatever is cut into it. */
    public double high(final double across, final double along) {
        return cut(natural(across, along), across, along);
    }

    /** The same as it is drawn and walked on: straight from point to point where nothing is cut into it. */
    public double drawn(final double across, final double along) {
        return cut(made(across, along), across, along);
    }

    /** How high it is there of what is so high uncut. */
    private double cut(final double uncut, final double across, final double along) {
        double high = uncut;
        for (final Dug pad : ((Cuts) pads).by(across, along)) {
            high = Math.min(high, pad.high(across, along));
        }
        return high;
    }

    /** How high the solid layer is under that spot: the land as nature left it, less the soft ground over it. */
    public double solid(final double across, final double along) {
        return natural(across, along) - soft;
    }

    /** How high the land was at that spot before anything was cut into it. */
    public double natural(final double across, final double along) {
        if (heights.isPresent()) {
            return heights.get().high(across, along);
        }
        final double fromX = side / 2 - across;
        final double fromZ = side / 2 - along;
        final double fall = Math.clamp((Math.hypot(fromX, fromZ) - reach) / scarp, 0, 1);
        final double basin = bell(Math.hypot(across + side / 2, along + side / 2) / basinOut);
        final double land = high * (1 - fall * fall * (3 - 2 * fall)) - basinDeep * basin * basin;
        // the valley: along the line from the plateau's corner to the basin's, its floor coming down evenly
        final double down = (fromX + fromZ) / Math.sqrt(2);
        final double beside = Math.abs(fromX - fromZ) / Math.sqrt(2);
        final double head = reach - valleyHead;
        final double foot = reach + scarp;
        // beyond the scarp's foot it goes on down, evenly, to the basin's deepest at the corner opposite
        final double far = side * Math.sqrt(2);
        final double floor = down <= head ? high : down >= foot ? -basinDeep * (down - foot) / (far - foot)
                : high * (1 - (down - head) / (foot - head));
        return land + (Math.min(land, floor) - land) * bell(beside / valleyWide);
    }
}
