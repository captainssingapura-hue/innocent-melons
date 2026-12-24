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
import com.example.fxsuite.vulkan.term.Upon;

import java.util.List;

/**
 * The bare woods of a land as one mass lying on it, seen through: a slab as thick as the highest tree, whose floor is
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

    private final Grove all;
    private final Grove bare;
    private final double wide;
    private final double deep;
    private final double most;

    /**
     * Of {@code grown}, in {@code shares}, on a land so {@code wide} and {@code deep} about the world's middle,
     * nowhere higher than {@code most}.
     */
    public Mantle(final List<WoodDrawn.Grown> grown, final List<Double> shares, final double wide, final double deep,
                  final double most) {
        this.all = new Grove(grown, shares);
        this.bare = new Grove(grown, shares, all);
        this.wide = wide;
        this.deep = deep;
        this.most = most;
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
     * What it is of: all of its wood; or, where its trees' {@code trunks} are drawn within it, all but those. The
     * ground
     * under it is shaded by it, unless something else shades that ({@code grounded}).
     */
    public Surface surface(final boolean trunks, final boolean grounded) {
        return new Lines(trunks ? bare : all).surface(grounded);
    }

    /** The eye's lines through {@code grove}. */
    private final class Lines {

        private final Grove grove;
        private final Point at = new Standpoint().at();
        private final Point way = new Point(new Eyeward().way().negated().node());
        private final Direction lies = new Upon().out();
        private final Point sun = new Point(new Sunward().way().node());
        private final Real up = sun.up().most(new Real(LOW));

        Lines(final Grove grove) {
            this.grove = grove;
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

        Surface surface(final boolean grounded) {
            final Real each = through().over(PLACES);
            final Real filled = grove.fills(way.up().times(way.up()).plus(new Real(LEAST * LEAST)).root()).times(grove
                    .amount()).times(each);
            final Real sunned = all.fills(up).over(steep());
            Real left = new Real(1);
            Real lit = new Real(0);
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
                final Real by = over.raised(grove.at(high).times(filled).times(still));
                lit = lit.plus(left.times(new Real(1).less(by)).times(over.raised(new
                        Real(1).less(all.under(high)).times(
                        sunned))));
                left = left.times(by);
            }
            final Real hidden = new Real(1).less(left);
            final Real ground = grounded ? new Real(1).mixed(ground(at.on(way, came), sunned), new Real(1)
                    .less(aloft)) : new Real(1);
            final Real veils = new Real(1).less(left.times(ground));
            final Real own = hidden.over(veils.most(new Real(LEAST)));
            final Vec3 hue = grove.hue();
            return new Surface(new Colour(hue.x(), hue.y(), hue.z()), List.of(), new Colour(0, 0, 0), 1).facing(new
                    Sunward()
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
        private Real ground(final Point there, final Real sunned) {
            final Real each = new Real(all.top()).over(steep()).over(SUNWARD);
            Real left = new Real(1);
            for (int place = 0; place < SUNWARD; place++) {
                final double share = (place + 0.5) / SUNWARD;
                final double wood = all.share(share - 0.5 / SUNWARD, share + 0.5 / SUNWARD);
                left = left.times(over(there, sun, each.times(place + 0.5)).raised(sunned.times(wood)));
            }
            return new Standpoint().light(left, up);
        }
    }
}
