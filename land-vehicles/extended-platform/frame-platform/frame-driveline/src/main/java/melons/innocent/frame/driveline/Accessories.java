package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.glm.core.Carrying;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What the belt turns beside the block, and what holds it there: a bracket each side, bolted to the timing cover; on
 * the right one the alternator, behind it, and an idler; on the left the air conditioning's compressor and the
 * tensioner. The pulleys on them are their own ({@link OnTheFront#driving}).
 *
 * @param ahead  what carries them to the engine's front
 * @param layout where the belt runs
 */
record Accessories(Carrying ahead, BeltLayout layout) {

    static final String ALTERNATOR = "alternator";
    static final String COMPRESSOR = "air conditioning compressor";
    static final String TENSIONER = "belt tensioner";
    static final String IDLER = "lower idler pulley";
    static final String UPPER_IDLER = "upper idler pulley";
    /** How far ahead what turns goes into the alternator and the compressor; and into the tensioner's arm. */
    static final double NOSE = 5.85;
    static final double ARM = 6.95;
    private static final int ROUND = 32;
    /** The brackets' plates: from how far ahead to how far. */
    private static final double BACK = 3.25;
    private static final double FACE = 4.25;
    private static final double GAP = 0.03;
    /** Where the tensioner's arm swings from, and where a bracket is bolted to the cover, on the right. */
    private static final Spot SWUNG = new Spot(-20.5, 7);
    private static final List<Spot> BOLTS = List.of(new Spot(8.5, 7.5), new Spot(12.5, 9.5));

    /** A bracket: the right one, or the left. */
    Part bracket(final boolean right) {
        final OnTheFront front = new OnTheFront(ahead);
        final int side = right ? 1 : -1;
        final BeltLayout.Turned big = right ? layout.alternator() : layout.compressor();
        final BeltLayout.Turned small = right ? layout.idler() : layout.tensioner();
        final Outlines outlines = new Outlines(ROUND);
        final List<Spot> all = new ArrayList<>(outlines.circle(big.at(), 4.6));
        all.addAll(outlines.circle(small.at(), 2.2));
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        for (final Spot bolt : BOLTS) {
            final Spot at = new Spot(side * bolt.u(), bolt.v());
            all.addAll(outlines.circle(at, 1.8));
            made.add(shapes.drum(front.at(at, FACE), front.at(at, FACE + 0.7), 0.85));
        }
        made.addFirst(new Plate(new Around(all).outline(), List.of(outlines.circle(big.at(), 3.1)),
                new Vec3(0, 0, (BACK + FACE) / 2), new Vec3(1, 0, 0), new Vec3(0, 1, 0), FACE - BACK).mesh());
        return front.part(right ? "alternator bracket" : "compressor bracket", Material.ALUMINIUM, true, front.named(
                "cover", new Vec3(0, 0, 0), "held", front.at(big.at(), BACK), "small",
                front.at(small.at(), FACE)), shapes.joined(made)).as(new DriveParts.AccessoryBracket());
    }

    /** The alternator, but for its pulley. */
    Part alternator() {
        return driven(ALTERNATOR, layout.alternator(), 6.2, 11.5).as(new DriveParts.BeltAlternator());
    }

    /** The compressor, but for its pulley. */
    Part compressor() {
        return driven(COMPRESSOR, layout.compressor(), 5.7, 13.5).as(new DriveParts.ClimateCompressor());
    }

    /** A round body {@code reach} long behind the bracket, its nose through it. */
    private Part driven(final String name, final BeltLayout.Turned turned, final double round, final double reach) {
        final OnTheFront front = new OnTheFront(ahead);
        final Shapes shapes = new Shapes(ROUND);
        final double from = BACK - GAP;
        final Spot at = turned.at();
        return front.part(name, Material.ALUMINIUM, true, front.named("held", front.at(at, BACK), "shaft",
                front.at(at, NOSE)), shapes.joined(List.of(
                shapes.drum(front.at(at, from - reach), front.at(at, from - reach * 0.55), round * 0.94),
                shapes.drum(front.at(at, from - reach * 0.55), front.at(at, from - reach * 0.45), round),
                shapes.drum(front.at(at, from - reach * 0.45), front.at(at, from), round * 0.94),
                shapes.drum(front.at(at, from), front.at(at, NOSE), 3))));
    }

    /** The idler between the crank and the alternator, on its bolt. */
    Part idler() {
        return rolling(IDLER, layout.idler(), FACE);
    }

    /** The idler beside the water pump, on the pump's own foot, {@code foot} ahead. */
    Part upperIdler(final double foot) {
        return rolling(UPPER_IDLER, layout.upperIdler(), foot);
    }

    private Part rolling(final String name, final BeltLayout.Turned turned, final double foot) {
        final OnTheFront front = new OnTheFront(ahead);
        final Shapes shapes = new Shapes(ROUND);
        return front.part(name, Material.STEEL, true, front.named("foot", front.at(turned.at(), foot), "belt",
                front.at(turned.at(), BeltLayout.AHEAD)), shapes.joined(List.of(
                shapes.drum(front.at(turned.at(), foot + GAP), front.at(turned.at(), BeltLayout.AHEAD - 1.4), 1.3),
                shapes.drum(front.at(turned.at(), BeltLayout.AHEAD - 1.4), front.at(turned.at(),
                        BeltLayout.AHEAD + 1.9), OnTheFront.BORE), front.pulley(turned, OnTheFront.BORE))))
                .as(new DriveParts.IdlerPulley());
    }

    /** The tensioner: a sprung arm that presses a pulley on the belt. The spring, in its foot, is not drawn. */
    Part tensioner() {
        final OnTheFront front = new OnTheFront(ahead);
        final BeltLayout.Turned turned = layout.tensioner();
        final Shapes shapes = new Shapes(ROUND);
        final List<Spot> arm = new ArrayList<>(new Outlines(ROUND).circle(SWUNG, 2.4));
        arm.addAll(new Outlines(ROUND).circle(turned.at(), 1.5));
        final double low = FACE + 1.7;
        return front.part(TENSIONER, Material.ALUMINIUM, true, front.named("foot", front.at(turned.at(), FACE),
                "shaft", front.at(turned.at(), ARM)), shapes.joined(List.of(
                shapes.drum(front.at(SWUNG, FACE + GAP), front.at(SWUNG, low), 2.8),
                new Plate(new Around(arm).outline(), List.of(), new Vec3(0, 0, low + 0.5), new Vec3(1, 0, 0),
                        new Vec3(0, 1, 0), 1).mesh()))).as(new DriveParts.BeltTensioner());
    }
}
