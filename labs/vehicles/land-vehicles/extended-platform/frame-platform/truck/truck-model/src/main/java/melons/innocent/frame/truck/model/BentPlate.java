package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.Skin;
import melons.innocent.frame.truck.spec.GussetSize;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * A plate bent once along its broad edge, and cut to draw in from there to its tip, whose corners are round: one closed
 * skin. Its bend is along the way ahead; it reaches to the left of it, and is bent back down, or up.
 *
 * @param size  how broad and how far reaching it is
 * @param thick how thick it is
 * @param bend  how round its bend is inside
 * @param back  how far it is bent back, from the face that lies on what it joins
 * @param up    whether it lies on that (1) or under it (-1)
 */
record BentPlate(GussetSize size, double thick, double bend, double back, int up) {

    private static final int BENT = 6;
    /** How round its tip's corners are; how steeply it draws in; how many pieces its edge is drawn in there. */
    private static final double TIP = 2;
    private static final double DRAWN = 2.5;
    private static final int PIECES = 16;
    /** How much of it is left flat past its bend at its foot's ends. */
    private static final double LEFT = 0.4;

    /** It cut across at one place ahead: its face away from what it lies on, and the one on it, from its foot's end. */
    private record Cut(List<Skin.Corner> outside, List<Skin.Corner> inside) {
    }

    Mesh mesh() {
        final Skin skin = new Skin();
        final List<Cut> cuts = places().stream().map(this::cut).toList();
        for (int k = 1; k < cuts.size(); k++) {
            between(skin, cuts.get(k - 1), cuts.get(k));
        }
        end(skin, cuts.getFirst(), -1);
        end(skin, cuts.getLast(), 1);
        return skin.formed();
    }

    /** How far in it reaches at {@code ahead} of its middle: all the way at its tip, and little at its foot's ends. */
    double reach(final double ahead) {
        final double at = Math.abs(ahead);
        final double tip = size.tip() / 2;
        if (at <= tip - TIP) {
            return size.reach();
        }
        if (at <= tip) {
            return size.reach() - TIP + Math.sqrt(Math.max(0, TIP * TIP - (at - tip + TIP) * (at - tip + TIP)));
        }
        final double least = thick + bend + LEFT;
        final double share = 1 - (at - tip) / (size.foot() / 2 - tip);
        return least + (size.reach() - TIP - least) * Math.pow(Math.max(0, share), DRAWN);
    }

    /** The places ahead it is drawn between, from its back end. */
    private List<Double> places() {
        final TreeSet<Double> all = new TreeSet<>();
        final double tip = size.tip() / 2;
        final double foot = size.foot() / 2;
        for (final int side : List.of(-1, 1)) {
            for (int k = 0; k <= BENT; k++) {
                all.add(side * (tip - TIP + TIP * Math.sin(Math.PI / 2 * k / BENT)));
            }
            for (int k = 1; k <= PIECES; k++) {
                all.add(side * (tip + (foot - tip) * k / PIECES));
            }
        }
        return List.copyOf(all);
    }

    private Cut cut(final double ahead) {
        final double round = thick + bend;
        final List<Skin.Corner> outside = new ArrayList<>(List.of(at(0, -back, ahead, -1, 0)));
        final List<Skin.Corner> inside = new ArrayList<>(List.of(at(thick, -back, ahead, 1, 0)));
        for (int k = 0; k <= BENT; k++) {
            final double turn = Math.PI / 2 * k / BENT;
            final double c = Math.cos(turn);
            final double s = Math.sin(turn);
            outside.add(at(round - round * c, thick - round + round * s, ahead, -c, s));
            inside.add(at(round - bend * c, thick - round + bend * s, ahead, c, -s));
        }
        outside.add(at(reach(ahead), thick, ahead, 0, 1));
        inside.add(at(reach(ahead), 0, ahead, 0, -1));
        return new Cut(outside, inside);
    }

    /** A corner {@code in} from the web and {@code over} the face it lies on, facing so far in and so far over. */
    private Skin.Corner at(final double in, final double over, final double ahead, final double facingIn,
                           final double facingOver) {
        return new Skin.Corner(new Vec3(-in, up * over, ahead), new Vec3(-facingIn, up * facingOver, 0));
    }

    private void between(final Skin skin, final Cut a, final Cut b) {
        for (int k = 1; k < a.outside().size(); k++) {
            skin.round(a.outside().get(k - 1), a.outside().get(k), b.outside().get(k), b.outside().get(k - 1));
            skin.round(a.inside().get(k - 1), a.inside().get(k), b.inside().get(k), b.inside().get(k - 1));
        }
        skin.flat(new Vec3(0, -up, 0), a.outside().getFirst().at(), a.inside().getFirst().at(),
                b.inside().getFirst().at(), b.outside().getFirst().at());
        final Vec3 along = b.outside().getLast().at().minus(a.outside().getLast().at());
        skin.flat(new Vec3(-along.z(), 0, along.x()).unit(), a.outside().getLast().at(), a.inside().getLast().at(),
                b.inside().getLast().at(), b.outside().getLast().at());
    }

    private void end(final Skin skin, final Cut at, final int ahead) {
        for (int k = 1; k < at.outside().size(); k++) {
            skin.flat(new Vec3(0, 0, ahead), at.outside().get(k - 1).at(), at.outside().get(k).at(),
                    at.inside().get(k).at(), at.inside().get(k - 1).at());
        }
    }
}
