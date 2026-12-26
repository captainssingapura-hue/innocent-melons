package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.LampCup;
import melons.innocent.bodyshop.spec.LampLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * The forms of a lamp let into a panel from behind.
 *
 * @param on      the panel's outer face
 * @param outline the corners of the opening in it
 * @param cup     how the lamp is let in
 * @param panel   how thick the panel is
 */
record LampForms(Faced on, Traced outline, LampCup cup, double panel) {

    private static final double OFF = 0.1;
    private static final int ROUND = 32;
    private static final double STEM = 0.7;
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** Its lens, its back level with the panel's. */
    Mesh lens() {
        return on.sheet(outline(-cup.gap()), List.of(), panel - cup.lens(), cup.lens());
    }

    /** What it is built in: a rim against the panel's back, and a bowl behind that. */
    Mesh housing() {
        return new Blocks().joined(List.of(on.sheet(outline(cup.lap()), List.of(outline(-cup.seat())),
                panel + OFF, cup.wall()), bowl().mesh()));
    }

    /** What throws its light, straight ahead: a drum on a stem from the bowl's back. */
    Mesh beam(final LampLines.Beam beam) {
        final Vec3 middle = on.at(beam.along(), beam.up(), panel + beam.in());
        return new Blocks().joined(List.of(
                new Shapes(ROUND).drum(middle.minus(AHEAD.times(beam.size() / 2)),
                        middle.plus(AHEAD.times(beam.size() / 2)), beam.round()),
                stem(middle)));
    }

    /** A bar of light {@code within} it, {@code under} the panel, on two stems. */
    Mesh bar(final Traced within, final double under, final double thick) {
        final double deep = panel + under;
        final int half = within.on().size() / 2;
        final double front = (within.on().get(half - 1) + within.on().get(half)) / 2 - 2;
        final double back = (within.on().getFirst() + within.on().getLast()) / 2 + 2;
        return new Blocks().joined(List.of(on.sheet(within, List.of(), deep, thick),
                stem(on.at(front, high(within, half - 1, half), deep + thick / 2)),
                stem(on.at(back, high(within, 0, within.on().size() - 1), deep + thick / 2))));
    }

    /** Where it is joined to the panel, the rim at the first corner of its opening. */
    Vec3 rim() {
        return on.at(outline.on().getFirst(), outline.up().getFirst(), panel);
    }

    /** Where what is in it is held, on the bowl's back. */
    Vec3 back(final double along, final double up) {
        return bowl().back(on.at(along, up, 0));
    }

    private Traced outline(final double beyond) {
        return cup.round(outline, beyond);
    }

    private Bowl bowl() {
        final Traced side = outline(cup.wall() / 2);
        final List<Vec3> edge = new ArrayList<>();
        for (int k = 0; k < side.on().size(); k++) {
            edge.add(on.at(side.on().get(k), side.up().get(k), panel + OFF + cup.wall()));
        }
        return new Bowl(edge, on.outward(), cup.deep(), cup.wall());
    }

    private double high(final Traced within, final int one, final int other) {
        return (within.up().get(one) + within.up().get(other)) / 2;
    }

    /** From {@code from} straight to the bowl's back. */
    private Mesh stem(final Vec3 from) {
        final Bowl bowl = bowl();
        return new Shapes(ROUND).drum(from, bowl.back(from).plus(bowl.out().times(OFF)), STEM);
    }
}
