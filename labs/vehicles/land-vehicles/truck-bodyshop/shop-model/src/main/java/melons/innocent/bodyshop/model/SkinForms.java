package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.CowlLines;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.RoofLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Pressing;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The forms of what covers a cab, each pressed or moulded from an outline onto the face its figures give it, or cut
 * flat: its edges bare.
 *
 * @param skins the figures
 */
record SkinForms(CabSkins skins) {

    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    /** How finely what lies on a side is cut, up: its bend at the belt on a cut. */
    private static final double SIDE = 8;
    private static final double FINE = 5;
    private static final double LONG = 40;

    /** On the right side, its outer face {@code over} the glue's outside, {@code deep} in from there. */
    Mesh side(final Traced outline, final List<Traced> holes, final double over, final double deep) {
        return new Pressing(drawn(outline), holes.stream().map(this::drawn).toList(), s -> new Vec3(skins.out(s.v())
                + over, s.v(), s.u()), OUT, deep, deep, deep, LONG, SIDE).mesh();
    }

    /** Up on the roof cap's right side, inside it. */
    Mesh high(final Traced outline, final double deep) {
        return new Pressing(drawn(outline), List.of(), s -> new Vec3(skins.out(s.v()) - CabSkins.OFF / 2, s.v(),
                s.u()), OUT, deep, deep, deep, LONG, LONG).mesh();
    }

    /** The roof cap: its shell with {@code holes} in its right side and in its left, and what closes it behind. */
    Mesh roof(final List<Traced> holes, final double deep) {
        final double back = skins.end() - CabSkins.OFF - deep;
        final double front = skins.roof().front();
        final List<Spot> all = List.of(new Spot(back, -RoofLines.ENDS), new Spot(front, -RoofLines.ENDS),
                new Spot(front, RoofLines.ENDS), new Spot(back, RoofLines.ENDS));
        final List<List<Spot>> cut = new ArrayList<>();
        for (final Traced hole : holes) {
            final List<Spot> right = drawn(skins.counted(hole));
            cut.add(right);
            cut.add(right.stream().map(s -> new Spot(s.u(), -s.v())).toList().reversed());
        }
        return new Blocks().joined(List.of(new Pressing(all, cut, s -> at(skins.over(s.u(), s.v())), UP, deep, deep,
                deep, FINE, FINE).mesh(), behind(back, deep)));
    }

    /** What closes the roof cap behind: a flat plate within its last rib. */
    private Mesh behind(final double back, final double deep) {
        final List<Double> across = new ArrayList<>();
        final List<Double> up = new ArrayList<>();
        for (double out = RoofLines.ENDS; out > -RoofLines.ENDS - 1; out -= FINE) {
            final Place on = skins.over(back, out);
            across.add(on.across());
            up.add(on.up() + (Math.abs(out) == RoofLines.ENDS ? -deep - CabSkins.OFF / 2 : 0));
        }
        return new Blocks().upright(drawn(new Traced(across, up).grown(-deep - CabSkins.OFF / 2)), List.of(), back,
                back + deep);
    }

    /** The windscreen's pane. */
    Mesh screen(final double deep) {
        final double foot = skins.screen().foot().up();
        final double top = skins.screen().top().up();
        final double half = skins.out(foot);
        final double round = skins.screen().round();
        final Traced drawn = new Traced(List.of(-half, half, half, -half), List.of(foot, foot, top, top))
                .rounded(round);
        return new Pressing(drawn(drawn), List.of(), s -> at(skins.ahead(s.u() / half, (s.v() - foot) / (top - foot))),
                AHEAD, deep, deep, deep, FINE, FINE).mesh();
    }

    /** The sheet at its foot. */
    Mesh cowl(final double deep) {
        final CowlLines cowl = new CowlLines();
        final List<Spot> all = List.of(new Spot(-cowl.half(), 0), new Spot(cowl.half(), 0),
                new Spot(cowl.half(), CowlLines.FRONT), new Spot(-cowl.half(), CowlLines.FRONT));
        return new Pressing(all, List.of(), s -> at(cowl.at(s.u(), s.v(), skins.cell())), UP, deep, deep, deep, FINE,
                FINE).mesh();
    }

    /** Flat across its back, its outer face {@code behind} the cell's, {@code deep}. */
    Mesh back(final Traced outline, final List<Traced> holes, final double behind, final double deep) {
        return new Blocks().upright(drawn(outline), holes.stream().map(this::drawn).toList(), skins.end() - behind,
                skins.end() - behind + deep);
    }

    /** The floor, {@code low} at its underside. */
    Mesh floor(final double low, final double deep) {
        final List<Spot> flat = drawn(skins.floor()).stream().map(s -> new Spot(s.v(), s.u())).toList();
        return new Plate(flat.reversed(), List.of(), new Vec3(0, low + deep / 2, 0), AHEAD, OUT, deep).mesh();
    }

    List<Spot> drawn(final Traced from) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k < from.on().size(); k++) {
            all.add(new Spot(from.on().get(k), from.up().get(k)));
        }
        return all;
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
