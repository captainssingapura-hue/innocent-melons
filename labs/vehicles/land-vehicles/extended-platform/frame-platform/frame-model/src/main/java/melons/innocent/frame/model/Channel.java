package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * A channel pressed from sheet, one side of a rail and as much of its top and bottom as its flanges are wide: an upright
 * web with holes in it, a round bend at its top and its bottom, and from each a flat flange, all of one thickness. It
 * runs as the rail does, bending with it, one closed skin from end to end. In centimetres, in the rail's own frame.
 *
 * @param run    how the sides it lies along run
 * @param cuts   the places along it is drawn between, from the front back, no hole across one
 * @param outer  whether it is the rail's outer side, its flanges running in; else the inner, its flanges running out
 * @param flange how wide its flanges are at each place along, from its web's back
 * @param thick  how thick its sheet is
 * @param bend   how round its corners are inside
 * @param holes  the holes in its web, each drawn along (ahead) and up
 */
public record Channel(Run run, List<Double> cuts, boolean outer, DoubleUnaryOperator flange, double thick, double bend,
               List<List<Spot>> holes) {

    public Channel {
        cuts = List.copyOf(cuts);
        holes = holes.stream().map(List::copyOf).toList();
        for (final double along : cuts) {
            final Section here = run.at(along);
            if (flange.applyAsDouble(along) <= bend + thick || here.top() - here.bottom() <= 2 * (bend + thick)) {
                throw new IllegalArgumentException("a channel's web and flanges are flat between its bends, at "
                        + along);
            }
        }
    }

    /** It, in one. */
    public Mesh mesh() {
        final Skin skin = new Skin();
        final Cutting cutting = new Cutting(this);
        final List<ChannelCut> at = cuts.stream().map(cutting::at).toList();
        for (int k = 1; k < at.size(); k++) {
            between(skin, at.get(k - 1), at.get(k));
        }
        end(skin, at.getFirst(), 1);
        end(skin, at.getLast(), -1);
        return skin.formed();
    }

    /** All of it between one cut and the next. */
    private void between(final Skin skin, final ChannelCut a, final ChannelCut b) {
        final List<List<Spot>> punched = holes.stream().filter(h -> within(h, a, b)).toList();
        for (int k = 1; k < a.outside().size(); k++) {
            if (k - 1 == ChannelCut.WEB && !punched.isEmpty()) {
                web(skin, a, b, punched);
            } else {
                skin.round(a.outside().get(k - 1), a.outside().get(k), b.outside().get(k), b.outside().get(k - 1));
                skin.round(a.inside().get(k - 1), a.inside().get(k), b.inside().get(k), b.inside().get(k - 1));
            }
        }
        final Vec3 edge = new Vec3(outer ? -1 : 1, 0, 0);
        for (final int k : List.of(0, a.outside().size() - 1)) {
            skin.flat(edge, a.outside().get(k).at(), a.inside().get(k).at(), b.inside().get(k).at(),
                    b.outside().get(k).at());
        }
    }

    /** Whether {@code hole} is between two cuts: refused if a cut or a bend goes through it. */
    private boolean within(final List<Spot> hole, final ChannelCut a, final ChannelCut b) {
        final double ahead = a.outside().getFirst().at().z();
        final double behind = b.outside().getFirst().at().z();
        final long in = hole.stream().filter(s -> s.u() < ahead && s.u() > behind).count();
        if (in > 0 && in < hole.size()) {
            throw new IllegalArgumentException("a hole cut across, between " + ahead + " and " + behind);
        }
        if (in > 0 && hole.stream().anyMatch(s -> s.v() >= lerp(a, b, ChannelCut.WEB, s).at().y()
                || s.v() <= lerp(a, b, ChannelCut.WEB + 1, s).at().y())) {
            throw new IllegalArgumentException("a hole through a bend, between " + ahead + " and " + behind);
        }
        return in > 0;
    }

    /** Its web between two cuts, with these holes in it. */
    private void web(final Skin skin, final ChannelCut a, final ChannelCut b, final List<List<Spot>> punched) {
        final int top = ChannelCut.WEB;
        final List<Spot> outline = new ArrayList<>();
        for (final Vec3 p : List.of(b.outside().get(top).at(), b.outside().get(top + 1).at(),
                a.outside().get(top + 1).at(), a.outside().get(top).at())) {
            outline.add(new Spot(p.z(), p.y()));
        }
        new Punch(outline, outline, punched, new Vec3(0, 0, 1), new Vec3(0, 1, 0), spot -> on(a, b, spot, true),
                spot -> on(a, b, spot, false)).into(skin);
    }

    /** Where {@code spot} of the drawing is on the web's outside, or its inside. */
    private Skin.Corner on(final ChannelCut a, final ChannelCut b, final Spot spot, final boolean outside) {
        final Skin.Corner there = outside ? lerp(a, b, ChannelCut.WEB, spot)
                : lerped(a.inside().get(ChannelCut.WEB), b.inside().get(ChannelCut.WEB), spot);
        return new Skin.Corner(new Vec3(there.at().x(), spot.v(), spot.u()), there.facing());
    }

    private Skin.Corner lerp(final ChannelCut a, final ChannelCut b, final int which, final Spot spot) {
        return lerped(a.outside().get(which), b.outside().get(which), spot);
    }

    /** Between two corners, as far along as {@code spot} is. */
    private Skin.Corner lerped(final Skin.Corner a, final Skin.Corner b, final Spot spot) {
        final double share = (a.at().z() - spot.u()) / (a.at().z() - b.at().z());
        return new Skin.Corner(a.at().plus(b.at().minus(a.at()).times(share)),
                a.facing().plus(b.facing().minus(a.facing()).times(share)));
    }

    /** Its end, cut square, facing ahead (1) or behind (-1). */
    private void end(final Skin skin, final ChannelCut at, final int ahead) {
        for (int k = 1; k < at.outside().size(); k++) {
            skin.flat(new Vec3(0, 0, ahead), at.outside().get(k - 1).at(), at.outside().get(k).at(),
                    at.inside().get(k).at(), at.inside().get(k - 1).at());
        }
    }
}
