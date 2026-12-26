package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Eyeward;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Standpoint;
import com.example.fxsuite.vulkan.term.Sunward;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.term.Upon;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * The winter woods of a land as one mass lying on it, seen through: a slab as thick as the highest tree, whose floor is
 * the
 * land. What a point of its outside hides is worked out as it is drawn: the eye's line is followed on through the slab
 * to
 * the ground, or out over a crest and into the next slope's, and at each of some places on the way so much is taken
 * from
 * what is behind as the wood there hides, by how high over the ground the place is and by how much wood stands at that
 * spot. One picture of the whole land says both ({@link Strewn}). So a slope that faces whoever looks is gone through
 * the
 * short way and one that falls away the long way; where no tree stands nothing is hidden, whatever shape the slab is
 * cut
 * to; and a line goes from one piece of it into the next with nothing to show for it.
 *
 * <p>It is lit as wood that lies any way; its trees keep the sun from each other, and from the ground the line comes
 * to, as
 * far as the picture says there is wood toward the sun from there: so the shadow of a wood falls beside it as well, as
 * far as the slab is cut wider than the wood.
 *
 * <p>Where some of its trees are evergreens, those are reckoned apart from the bare ones, each with its own shape by
 * height and its own colour; the picture says how much of what stands at a spot is theirs, and what is seen is as much
 * of
 * either's colour as each adds to what is seen.
 *
 * <p>A mesh of it says where each point is and which way the land faces under it, and nothing more.
 */
public final class Mantle {

    /** In how many places the wood is asked for on the way through it, and on the way from the ground to the sun. */
    private static final int PLACES = 10;
    private static final int SUNWARD = 3;
    /** No line is followed further: a wood so deep lets next to nothing by. And how much further than to where the
            ground
     * would be, were it as even as where the line comes in. */
    private static final double FURTHEST = 15_000;
    private static final double ON = 1.6;
    /** The least that is let by anywhere, straight up, and how low the sun is at the least taken to be. */
    private static final double DARKEST = 0.02;
    private static final double LOW = 0.15;
    private static final double LEAST = 1e-4;

    private final Stood all;
    private final Stood crowns;
    private final Stood leafless;
    private final double wide;
    private final double deep;
    private final double most;

    /**
     * Of {@code grown}, in {@code shares}, on a land so {@code wide} and {@code deep} about the world's middle,
     * nowhere higher than {@code most}.
     */
    public Mantle(final List<WoodDrawn.Grown> grown, final List<Double> shares, final double wide, final double deep,
                  final double most) {
        final Optional<Grove> bare = grove(grown, shares, false);
        final Optional<Grove> green = grove(grown, shares, true);
        this.all = new Stood(bare, green, false);
        this.crowns = new Stood(crowns(grown, shares, bare, false), crowns(grown, shares, green, true), false);
        this.leafless = new Stood(crowns.bare(), crowns.green(), true);
        this.wide = wide;
        this.deep = deep;
        this.most = most;
    }

    /** What of its trees something else draws within it: nothing, their trunks, or those and all of the evergreens. */
    public enum Apart { NOTHING, TRUNKS, EVERGREENS }

    /** Those of {@code grown} that are evergreens, or those that are not: nothing, where none of them stands. */
    private Optional<Grove> grove(final List<WoodDrawn.Grown> grown, final List<Double> shares, final boolean green) {
        final Some some = new Some(grown, shares, green);
        return some.any() ? Optional.of(new Grove(some.trees(), some.each())) : Optional.empty();
    }

    /** The same without what the coarsest stage of a tree keeps. */
    private Optional<Grove> crowns(final List<WoodDrawn.Grown> grown, final List<Double> shares,
                                   final Optional<Grove> whole, final boolean green) {
        final Some some = new Some(grown, shares, green);
        return whole.map(grove -> new Grove(some.trees(), some.each(), grove));
    }

    /** Some of a wood's trees, the evergreens or the others, and how many of those each is, of one. */
    private record Some(List<WoodDrawn.Grown> grown, List<Double> shares, boolean green) {

        private IntStream which() {
            return IntStream.range(0, grown.size()).filter(one -> grown.get(one).kind().evergreen() == green);
        }

        private double sum() {
            return which().mapToDouble(shares::get).sum();
        }

        private boolean any() {
            return sum() > 0;
        }

        private List<WoodDrawn.Grown> trees() {
            return which().mapToObj(grown::get).toList();
        }

        private List<Double> each() {
            return which().mapToObj(one -> shares.get(one) / sum()).toList();
        }
    }

    /** How thick it is: a mesh of it has its top so high over the land. */
    public double thick() {
        return all.top();
    }

    /** What the picture of a land nobody is to wear it over comes to: half let by. */
    public Layers afar() {
        return new Layers(1, List.of(new int[] {0xff808080}));
    }

    /**
     * What it is of where whoever draws it says from how far off it is there at all, as {@link #within} tells it: at
     * each place the eye's line comes through, as much of its wood as is told for how far that is from the eye, all of
     * it further off and none nearer, for a wood whose nearer trees something else draws one by one. The ground under
     * it is shaded by all of the wood wherever it is.
     */
    public Surface beyond(final Apart apart, final boolean grounded) {
        return lines(apart, true).surface(grounded);
    }

    /** What of it is left where something else draws every one of its trees: their shade on the ground. */
    public Surface shade() {
        return lines(Apart.NOTHING, true).shade();
    }

    /**
     * What a draw of it made for {@link #beyond} is told, in place of a colour: from how far off, in centimetres, there
     * is anything of it, and from how far all of it is there.
     */
    public Vec3 within(final double from, final double all) {
        return new Vec3(from, 1 / Math.max(1, all - from), 0);
    }

    private Lines lines(final Apart apart, final boolean beyond) {
        return new Lines(switch (apart) {
            case NOTHING -> all;
            case TRUNKS -> crowns;
            case EVERGREENS -> leafless;
        }, beyond);
    }

    /**
     * What it is of: all of its wood; or, where its trees' {@code trunks} are drawn within it, all but those. The
     * ground
     * under it is shaded by it, unless something else shades that ({@code grounded}).
     */
    public Surface surface(final Apart apart, final boolean grounded) {
        return lines(apart, false).surface(grounded);
    }

    /** The eye's lines through {@code grove}. */
    private final class Lines {

        private final Stood grove;
        private final boolean beyond;
        private final Point at = new Standpoint().at();
        private final Point way = new Point(new Eyeward().way().negated().node());
        private final Direction lies = new Upon().out();
        private final Point sun = new Point(new Sunward().way().node());
        private final Real up = sun.up().most(new Real(LOW));

        Lines(final Stood grove, final boolean beyond) {
            this.grove = grove;
            this.beyond = beyond;
        }

        private Pictured picture(final Point there) {
            return new Pictured(0, there.across().over(wide).plus(new Real(0.5)), there.along().over(deep).plus(new
                    Real(
                    0.5)));
        }

        /** What of light from straight above is let by at a spot, and never none. */
        private Real over(final Point from, final Point going, final Real far) {
            return picture(from.on(going, far)).number().most(new Real(DARKEST));
        }

        /** How high over the ground a spot is. */
        private Real high(final Point spot) {
            return spot.up().less(picture(spot).finely().times(most));
        }

        /** How much higher over the ground a line comes with each centimetre it goes on, by how the land lies. */
        private Real rises(final Point going) {
            final Point faces = new Point(lies.node());
            final Real across = going.across().times(faces.across());
            final Real along = going.along().times(faces.along());
            return across.plus(going.up().times(faces.up())).plus(along).over(faces.up().most(new Real(0.05)));
        }

        /** How steeply the sun's light comes through the slab. */
        private Real steep() {
            return rises(sun).most(new Real(LOW));
        }

        /** How far on a line is followed. */
        private Real through() {
            final double far = ON * all.top();
            return new Real(far).over(rises(way).times(-1).most(new Real(far / FURTHEST)));
        }

        /** How long a stretch of it is taken to be, of how long it is, so far on: none where nothing of it is there. */
        private Real there(final Real each, final Real far) {
            final Point told = new Tint().numbers();
            return beyond ? each.times(new Standpoint().away().plus(far).less(told.across()).times(told.up())
                    .held(0, 1)) : each;
        }

        /** The shade of all of it on the ground, and nothing else. */
        Surface shade() {
            final Real each = through().over(PLACES);
            Real aloft = new Real(1);
            Real came = new Real(0);
            Real was = new Real(all.top());
            for (int place = 0; place < PLACES; place++) {
                final Real high = high(at.on(way, each.times(place + 0.5)));
                final Real still = aloft.times(high.past(new Real(0)));
                came = came.plus(aloft.times(each).times(was.over(was.less(high).most(new Real(1))).mixed(new Real(1),
                        still).held(0, 1)));
                was = high.most(new Real(0));
                aloft = still;
            }
            final Real light = new Real(1).mixed(ground(at.on(way, came)), new Real(1).less(aloft));
            return new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0, 0), 1).facing(new Sunward().way())
                    .shaded(new Real(0), new Real(0)).veiling(new Real(1).less(light));
        }

        Surface surface(final boolean grounded) {
            final Real each = through().over(PLACES);
            final Real level = way.up().times(way.up()).plus(new Real(LEAST * LEAST)).root();
            Real left = new Real(1);
            Real lit = new Real(0);
            Real greenlit = new Real(0);
            // whether the line is still over the ground; how far it came before it was not; and how high it was last
            Real aloft = new Real(1);
            Real came = new Real(0);
            Real was = new Real(all.top());
            for (int place = 0; place < PLACES; place++) {
                final Real far = each.times(place + 0.5);
                final Real high = high(at.on(way, far));
                final Real over = over(at, way, far);
                final Real still = aloft.times(high.past(new Real(0)));
                came = came.plus(aloft.times(each).times(was.over(was.less(high).most(new Real(1))).mixed(new Real(1),
                        still)
                        .held(0, 1)));
                was = high.most(new Real(0));
                aloft = still;
                final Real green = grove.mixed() ? picture(at.on(way, far)).solid() : new Real(0);
                final Stood.Filled here = grove.filled(high, level, green);
                final Real by = over.raised(here.all().times(there(each, far)).times(still));
                final Real sunlit = left.times(new Real(1).less(by)).times(over.raised(all.over(high, up, green)
                        .over(steep())));
                lit = lit.plus(sunlit);
                greenlit = greenlit.plus(sunlit.times(here.green().over(here.all().most(new Real(1e-9)))));
                left = left.times(by);
            }
            final Real hidden = new Real(1).less(left);
            final Real ground = grounded ? new Real(1).mixed(ground(at.on(way, came)), new Real(1)
                    .less(aloft)) : new Real(1);
            final Real veils = new Real(1).less(left.times(ground));
            final Real own = hidden.over(veils.most(new Real(LEAST)));
            return new Surface(grove.hue(false), grove.mixed() ? List.of(new Term("evergreens", grove.hue(true),
                    greenlit.over(lit.most(new Real(1e-6))).held(0, 1), 1)) : List.of(), new Colour(0, 0, 0), 1)
                    .facing(new Sunward()
                    .way()).shaded(own, ball().times(lit).over(hidden.most(new Real(LEAST))).times(own)).veiling(veils);
        }

        /** Of the sun's light, what a ball shows on the mean of what is seen of it, by how far round the sun is. */
        private Real ball() {
            final Real toward = new Sunward().way().dot(new Eyeward().way()).held(-1, 1);
            return new Real(1).less(toward.times(toward)).most(new Real(0)).root().plus(new
                    Real(Math.PI).less(toward.arc())
                    .times(toward)).times(2 / (3 * Math.PI));
        }

        /** How light the ground is at a spot, of how light it is in the open. */
        private Real ground(final Point there) {
            final Real each = new Real(all.top()).over(steep()).over(SUNWARD);
            Real left = new Real(1);
            for (int place = 0; place < SUNWARD; place++) {
                final double share = (place + 0.5) / SUNWARD;
                final Real far = each.times(place + 0.5);
                final Real green = all.mixed() ? picture(there.on(sun, far)).solid() : new Real(0);
                left = left.times(over(there, sun, far).raised(all.between(share - 0.5 / SUNWARD, share + 0.5
                        / SUNWARD, up, green).over(steep())));
            }
            return new Standpoint().light(left, up);
        }
    }
}
