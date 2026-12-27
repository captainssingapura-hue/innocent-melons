package melons.innocent.extended.belts;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How what a belt turns is held beside an engine: a bracket's plate, what is on it and what rolls on its face. Any
 * engine's, by its figures.
 *
 * @param front the belt it is for
 * @param back  how far ahead the bracket's back is
 * @param face  and its face
 * @param sizes how large it is round what it holds
 */
public record Held(OnTheFront front, double back, double face, Bracing sizes) {

    private static final int ROUND = 32;
    private static final double GAP = 0.03;

    /** One of a pickup's sizes. */
    public Held(final OnTheFront front, final double back, final double face) {
        this(front, back, face, new Bracing(4.6, 3.1, 2.2, 1.8, 0.85, 1.5));
    }

    /**
     * How far round a bracket goes past the middle of each thing on it.
     *
     * @param big   round what goes through it
     * @param hole  the hole for that
     * @param small round what is on its face
     * @param bolt  round a bolt
     * @param head  that bolt's head
     * @param leg   a leg behind it
     */
    public record Bracing(double big, double hole, double small, double bolt, double head, double leg) {
    }

    /**
     * What a bracket is bolted by.
     *
     * @param at   where
     * @param from how far ahead what it is bolted to is; if less than the bracket's back, a leg reaches to it
     */
    public record Bolt(Spot at, double from) {
    }

    /**
     * A round body behind a bracket.
     *
     * @param round how far round it is
     * @param reach how far back it reaches
     * @param nose  how far ahead what turns goes into it
     */
    public record Body(double round, double reach, double nose) {
    }

    /** A bracket called {@code name}, holding {@code big} by their noses and {@code small} on its face. */
    public Part bracket(final String name, final List<Spot> big, final List<Spot> small, final List<Bolt> bolts) {
        final Outlines outlines = new Outlines(ROUND);
        final Shapes shapes = new Shapes(ROUND);
        final List<Spot> all = new ArrayList<>();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("cover", new Vec3(0, 0, 0));
        for (int k = 0; k < big.size(); k++) {
            all.addAll(outlines.circle(big.get(k), sizes.big()));
            named.put(k == 0 ? "held" : "held " + (k + 1), front.at(big.get(k), back));
        }
        for (int k = 0; k < small.size(); k++) {
            all.addAll(outlines.circle(small.get(k), sizes.small()));
            named.put(k == 0 ? "small" : "small " + (k + 1), front.at(small.get(k), face));
        }
        final List<Mesh> made = new ArrayList<>();
        for (final Bolt bolt : bolts) {
            all.addAll(outlines.circle(bolt.at(), sizes.bolt()));
            made.add(shapes.drum(front.at(bolt.at(), face), front.at(bolt.at(), face + 0.7), sizes.head()));
            if (bolt.from() < back) {
                made.add(shapes.drum(front.at(bolt.at(), bolt.from() + GAP), front.at(bolt.at(), back), sizes.leg()));
            }
        }
        made.addFirst(new Plate(new Hull(all).outline(),
                big.stream().map(at -> outlines.circle(at, sizes.hole())).toList(),
                new Vec3(0, 0, (back + face) / 2), new Vec3(1, 0, 0), new Vec3(0, 1, 0), face - back).mesh());
        return front.part(name, Material.ALUMINIUM, true, named, shapes.joined(made))
                .as(new DriveParts.AccessoryBracket());
    }

    /** A body the belt turns something in, behind the bracket, its nose through it. */
    public Part driven(final String name, final Spot at, final Body body) {
        final Shapes shapes = new Shapes(ROUND);
        final double from = back - GAP;
        final double reach = body.reach();
        final double round = body.round();
        return front.part(name, Material.ALUMINIUM, true, front.named("held", front.at(at, back), "shaft",
                front.at(at, body.nose())), shapes.joined(List.of(
                shapes.drum(front.at(at, from - reach), front.at(at, from - reach * 0.55), round * 0.94),
                shapes.drum(front.at(at, from - reach * 0.55), front.at(at, from - reach * 0.45), round),
                shapes.drum(front.at(at, from - reach * 0.45), front.at(at, from), round * 0.94),
                shapes.drum(front.at(at, from), front.at(at, body.nose()), 3))));
    }

    /** An idler on its bolt, on something's face {@code foot} ahead. */
    public Part rolling(final String name, final BeltLayout.Turned turned, final double foot) {
        final double ahead = front.layout().ahead();
        final Shapes shapes = new Shapes(ROUND);
        return front.part(name, Material.STEEL, true, front.named("foot", front.at(turned.at(), foot), "belt",
                front.at(turned.at(), ahead)), shapes.joined(List.of(
                shapes.drum(front.at(turned.at(), foot + GAP), front.at(turned.at(), ahead - 1.4), 1.3),
                shapes.drum(front.at(turned.at(), ahead - 1.4), front.at(turned.at(), ahead + 1.9), OnTheFront.BORE),
                front.pulley(turned, OnTheFront.BORE)))).as(new DriveParts.IdlerPulley());
    }

    /**
     * A tensioner: a sprung arm that presses a pulley on the belt. The spring, in its foot, is not drawn.
     *
     * @param turned   its pulley
     * @param foot     where on the bracket it is said to be
     * @param swung    where its arm swings from
     * @param standing how far its arm stands off the bracket's face
     */
    public Part tensioner(final String name, final BeltLayout.Turned turned, final Spot foot, final Spot swung,
                   final double standing) {
        final Shapes shapes = new Shapes(ROUND);
        final List<Spot> arm = new ArrayList<>(new Outlines(ROUND).circle(swung, 2.4));
        arm.addAll(new Outlines(ROUND).circle(turned.at(), 1.5));
        final double low = face + standing;
        return front.part(name, Material.ALUMINIUM, true, front.named("foot", front.at(foot, face),
                "shaft", front.at(turned.at(), low + 1)), shapes.joined(List.of(
                shapes.drum(front.at(swung, face + GAP), front.at(swung, low), 2.8),
                new Plate(new Hull(arm).outline(), List.of(), new Vec3(0, 0, low + 0.5), new Vec3(1, 0, 0),
                        new Vec3(0, 1, 0), 1).mesh()))).as(new DriveParts.BeltTensioner());
    }
}
