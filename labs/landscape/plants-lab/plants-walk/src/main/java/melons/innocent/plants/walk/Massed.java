package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Eyeward;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Sunward;
import com.example.fxsuite.vulkan.term.Surface;
import melons.innocent.plants.tree.Stage;

import java.util.Arrays;
import java.util.List;

/**
 * A square block of bare wood as one mesh, for where no tree of it is told from the next: a box round all its trees, as
 * high as the highest, seen through. What a point of it hides is worked out as it is drawn ({@link Through}), by
 * how far the eye looks on through the block from there, until it comes out of a side or to the ground, and by how much
 * wood the trees have at the heights it passes: light is let by so many trees as each of them lets it by, so it falls
 * off evenly with the way. So the block is open from above, and closed from the side, and thin at its top, where few
 * trees reach.
 *
 * <p>Unless it is {@code even}, crowns and the gaps among them are told: a small picture says of each spot of the block
 * how much light its trees let by there, and is read where the eye's line goes through the crowns. It is worked out
 * from
 * where each bough is and is of nothing drawn.
 *
 * <p>It is lit as wood is that lies any way: of the sun's light as much as a ball has, on the mean of the side of it
 * that
 * is seen. {@code shaded}, its trees keep the sun from each other and from the ground under them besides, as much as
 * they
 * hide of a view from the sun.
 *
 * <p>All of it is by rule, from where its trees stand and what each grown tree is ({@link Reckoned}).
 */
public final class Massed {

    private final Reckoned wood;

    /**
     * The block {@code across} centimetres each way about its middle that {@code planted}, of {@code grown}, are: all
     * of their boughs; or, where their {@code trunks} are drawn besides, all that the coarsest stage of a tree drops.
     */
    public Massed(final List<WoodDrawn.Grown> grown, final List<WoodDrawn.Planted> planted, final double across,
                  final boolean trunks) {
        this.wood = new Reckoned(grown, planted, across, bough -> !trunks || !Stage.WHOLE.keeps(bough));
    }

    /** Its mesh, a box with nothing under it, its middle on the ground: each point says where in the block it is. */
    public Mesh mesh() {
        final Forming forming = new Forming(new Vec3(0, wood.top() / 2, 0));
        final Vec3 half = new Vec3(wood.half(), wood.top() / 2, wood.half());
        for (final Vec3 out : List.of(new Vec3(0, 1, 0), new Vec3(1, 0, 0), new Vec3(-1, 0, 0), new Vec3(0, 0, 1),
                new Vec3(0, 0, -1))) {
            final Vec3 one = new Vec3(out.y(), out.z(), out.x());
            final Vec3 other = out.cross(one);
            final int[] corner = new int[4];
            for (int which = 0; which < 4; which++) {
                final Vec3 at = out.plus(one.times(which == 0 || which == 3 ? -1 : 1)).plus(other.times(which < 2 ? -1
                        : 1));
                final Vec3 stands = new Vec3(at.x() * half.x(), (at.y() + 1) * half.y(), at.z() * half.z());
                corner[which] = forming.point(stands, out, stands);
            }
            forming.faced(corner[0], corner[1], corner[2]);
            forming.faced(corner[0], corner[2], corner[3]);
        }
        return forming.formed();
    }

    /** What its trees let by of the light from straight above, spot by spot: what its mesh wears. */
    public Layers picture() {
        return new Layers(wood.across(), wood.across(), List.of(Arrays.stream(wood.over()).mapToInt(left -> 0xff000000
                | (int) Math.round(255 * left) * 0x010101).toArray()));
    }

    /** What the mesh is of. */
    public Surface surface(final boolean even, final boolean shaded) {
        final Through through = new Through(wood, new Seen().at(), new Point(new Eyeward().way().negated().node()));
        final Real left = even ? through.depth().left() : through.left();
        final Real hidden = new Real(1).less(left);
        final Vec3 hue = wood.hue();
        final Surface plain = new Surface(new Colour(hue.x(), hue.y(), hue.z()), List.of(), new Colour(0, 0, 0),
                1).facing(
                new Sunward().way());
        if (!shaded) {
            return plain.shaded(new Real(1), lit()).veiling(hidden);
        }
        final Real veils = new Real(1).less(left.times(through.ground(even)));
        // its own colour shows by as much as it veils, and is only of the wood
        final Real own = hidden.over(veils.most(new Real(1e-4)));
        return plain.shaded(own, lit().times(through.reached()).times(own)).veiling(veils);
    }

    /** Of the sun's light, what a ball shows on the mean of what is seen of it, by how far round the sun is. */
    private Real lit() {
        final Real toward = new Sunward().way().dot(new Eyeward().way()).held(-1, 1);
        return new Real(1).less(toward.times(toward)).most(new Real(0)).root().plus(new Real(Math.PI).less(toward.arc())
                .times(toward)).times(2 / (3 * Math.PI));
    }

    /** What it lets by of what is behind it, looked straight down on or level: by the rule, for the whole of it. */
    public double lets(final double up) {
        final Steeps steeps = new Steeps();
        final double[] from = wood.from();
        int above = 1;
        while (above < from.length - 1 && steeps.degrees(above) < up) {
            above++;
        }
        final double low = Math.sin(Math.toRadians(steeps.degrees(above - 1)));
        final double share = (Math.sin(Math.toRadians(up)) - low) / (Math.sin(Math.toRadians(steeps.degrees(above))) -
                low);
        return Math.exp(-(from[above - 1] + (from[above] - from[above - 1]) * share) / Math.sin(Math.toRadians(up)));
    }

    Reckoned wood() {
        return wood;
    }
}
