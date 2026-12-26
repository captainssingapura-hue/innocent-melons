package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Sunward;

import java.util.Arrays;

/**
 * What the eye's line meets of a block of wood, as an expression: it comes into the block at a point and goes on one
 * way, until it is out of a side or at the ground.
 */
final class Through {

    /** No way is taken to be more level than this, and no height is told closer than within so many centimetres. */
    private static final double LEAST = 1e-4;
    private static final double HAIR = 5;
    /** How low the sun is at the least taken to be: the sine of how high. */
    private static final double LOW = 0.05;
    /**
     * In how many places the crowns are told on the way through them, and the share of the wood they are taken to be.
     */
    private static final int PLACES = 4;
    private static final double CROWNS = 0.8;
    /** Of the light on open ground, how many parts are the sun's to one of all else, the sun straight above. */
    private static final double SUNS = 2;

    private final Reckoned wood;
    private final Point at;
    private final Point way;
    private final Real far;
    private final Real falls;

    Through(final Reckoned wood, final Point at, final Point way) {
        this.wood = wood;
        this.at = at;
        this.way = way;
        this.falls = way.up().times(way.up()).plus(new Real(LEAST * LEAST)).root();
        final double half = wood.top() / 2;
        this.far = out(at.across(), way.across(), wood.half()).least(out(at.along(), way.along(), wood.half())).least(
                out(at.up().less(new Real(half)), way.up(), half)).most(new Real(0));
    }

    /** How far on it is out past {@code reach}, one way or the other, going so from {@code from}. */
    private Real out(final Real from, final Real going, final double reach) {
        final Real square = going.times(going).plus(new Real(LEAST * LEAST));
        return new Real(reach).times(square.root()).less(from.times(going)).over(square);
    }

    /** How much of all its wood is under a height, of each like piece of ground. */
    private Real under(final Real height) {
        final double[] bands = wood.bands();
        final double each = wood.top() / bands.length;
        Real sum = new Real(0);
        double was = 0;
        for (int band = 0; band < bands.length; band++) {
            final double now = bands[band] / each;
            sum = sum.plus(height.less(new Real(band * each)).most(new Real(0)).times(now - was));
            was = now;
        }
        return sum;
    }

    /** How high so much of its wood is under. */
    private double high(final double share) {
        final double[] bands = wood.bands();
        double left = share * all();
        int band = 0;
        while (band < bands.length - 1 && left > bands[band]) {
            left -= bands[band++];
        }
        return (band + Math.clamp(left / bands[band], 0, 1)) * wood.top() / bands.length;
    }

    private double all() {
        return Arrays.stream(wood.bands()).sum();
    }

    /** How much more of a view the wood fills from {@code up}, the sine of how steep, than from level. */
    private Real fuller(final Real up) {
        final Steeps steeps = new Steeps();
        final double[] from = wood.from();
        Real sum = new Real(1);
        double was = 0;
        for (int one = 1; one < from.length; one++) {
            final double low = Math.sin(Math.toRadians(steeps.degrees(one - 1)));
            final double now = (from[one] - from[one - 1]) / from[0] / (Math.sin(Math.toRadians(steeps.degrees(one))) -
                    low);
            sum = sum.plus(up.less(new Real(low)).most(new Real(0)).times(now - was));
            was = now;
        }
        return sum;
    }

    /** How deep the wood is that is looked through: of light, so much as {@link Real#left} says is let by. */
    Real depth() {
        final Real other = at.up().plus(way.up().times(far));
        final Real lower = at.up().least(other).less(new Real(HAIR));
        final Real upper = at.up().most(other).plus(new Real(HAIR));
        return under(upper).less(under(lower)).over(upper.less(lower)).times(fuller(falls)).times(far);
    }

    /**
     * What is let by, the crowns told: the same depth of wood, shared among places on the way through the crowns, and
     * each place letting by as much more or less than the mean as the picture says it does.
     */
    Real left() {
        final Real down = way.up().times(-1).most(new Real(LEAST));
        final Real from = at.up().less(new Real(high(1 - (1 - CROWNS) / 2))).over(down).held(0,
                1e7).least(far.times(0.5));
        final Real to = at.up().less(new Real(high((1 - CROWNS) / 2))).over(down).held(0, 1e7).least(far).most(from);
        final Real each = depth().over(PLACES * mean());
        Real left = new Real(1);
        for (int place = 0; place < PLACES; place++) {
            final Real there = from.mixed(to, new Real((place + 0.5) / PLACES));
            left = left.times(new Pictured(0, share(at.across().plus(way.across().times(there))), share(at.along().plus(
                    way.along().times(there)))).number().most(new Real(0.02)).raised(each));
        }
        return left;
    }

    /**
     * How deep the wood is from straight above, on the whole: of light, that much is let by on the mean of all spots.
     */
    private double mean() {
        return -Math.log(Arrays.stream(wood.over()).average().orElseThrow());
    }

    private Real share(final Real from) {
        return from.over(2 * wood.half()).plus(new Real(0.5));
    }

    private Real sun() {
        return new Point(new Sunward().way().node()).up().most(new Real(LOW));
    }

    /** How deep the wood is toward the sun, from a height up. */
    private Real sunward(final Real height) {
        return new Real(all()).less(under(height)).most(new Real(0)).times(fuller(sun())).over(sun());
    }

    /** How much of the sun reaches the wood that is seen, on the mean of all of it on the way. */
    Real reached() {
        final Real deep = depth().most(new Real(0.01));
        final Real more = fuller(sun()).over(sun()).times(way.up().times(-1).most(new
                Real(0))).over(fuller(falls)).plus(
                new Real(1));
        return sunward(at.up()).left().times(new Real(1).less(deep.times(more).left())).over(more.times(new
                Real(1).less(
                deep.left())));
    }

    /**
     * How light the ground the line comes to is, of how light it is in the open; one, where it comes to none. The
     * crowns
     * told, their shadow is what they let by on the way from there to the sun, read where that goes through them.
     */
    Real ground(final boolean even) {
        final Real lands = new Real(HAIR).less(at.up().plus(way.up().times(far))).past(new Real(0));
        final Real deep = sunward(new Real(0));
        final Point sunward = new Point(new Sunward().way().node());
        final Real up = new Real(high(0.5)).over(sun());
        final Real through = even ? deep.left() : new Pictured(0, share(at.across().plus(way.across().times(far)).plus(
                sunward.across().times(up))), share(at.along().plus(way.along().times(far)).plus(sunward.along().times(
                        up)))).number().most(new Real(0.02)).raised(deep.over(mean()));
        final Real light = through.times(sun()).times(SUNS).plus(new Real(1)).over(sun().times(SUNS)
                .plus(new Real(1)));
        return new Real(1).mixed(light, lands);
    }
}
