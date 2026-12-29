package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.under.Sheets;
import melons.innocent.grounds.works.under.Slab;
import melons.innocent.road.sections.dressing.Guard;

import java.util.ArrayList;
import java.util.List;

/**
 * The fence on a wall beyond an edge of a part of a road, as its specification has it: wires one over another, and
 * behind them the posts they are strung on, let into the wall. It stands upright from the wall's face however that
 * leans, so that nothing is caught on the wall's top. It is met as if there were no room between the wires.
 *
 * @param said   it and its wall
 * @param beside where the wall stands
 * @param begins how far along the section the part begins
 */
record Fencing(Guard.Fenced said, Beside beside, double begins) implements Guarding {

    /** How far behind the wall's face its wires are, how thick what is met of them is; and its posts, behind those. */
    private static final double WIRES = 2;
    private static final double THICK = 6;
    private static final double POST = 10;
    private static final double HALF = 5;
    /** How far its posts are let into the wall. */
    private static final double LET = 20;
    /** How broad a wire is as it is seen, and how far apart they are at most. */
    private static final double BROAD = 3;
    private static final double APART = 40;

    /** Where it stands: on the wall, counted from that one's face and from its top. */
    private Beside on() {
        return new Beside(beside.strip(0, said.wide(), said.wall()), beside.right(), -said.wide());
    }

    @Override
    public List<List<Cast>> casts() {
        return new Slab(on().strip(WIRES, WIRES + THICK, said.high()), said.high()).casts();
    }

    @Override
    public Sheet faces() {
        final List<Patch> patches = new ArrayList<>();
        final Beside on = on();
        final int wires = (int) Math.ceil(said.high() / APART);
        for (int wire = 1; wire <= wires; wire++) {
            final double high = said.high() * wire / wires;
            final double[][] across = {{WIRES, high - BROAD}, {WIRES, high}};
            on.drawn(across, -1, patches);
            on.drawn(across, 1, patches);
        }
        final Strip head = on.strip(WIRES, WIRES + POST, said.high());
        final Strip foot = on.strip(WIRES, WIRES + POST, -LET);
        new Posting(beside, begins, said.apart()).places().forEach(s -> patches.addAll(new Sheets().round(new Cast(cut(
                head, s), cut(foot, s)))));
        return new Sheet(patches, new Cover(new Materials.Steel()));
    }

    /** A post so far along the part, cut across where {@code strip} goes. */
    private Flat cut(final Strip strip, final double s) {
        final double there = s * strip.along().getLast() / beside.top().along().getLast();
        final Spot left = strip.leftAt(there);
        final Spot right = strip.rightAt(there);
        final Spot over = right.minus(left);
        final Spot aside = new Spot(-over.along(), 0, over.across()).unit().times(HALF);
        return new Flat(List.of(left.minus(aside), right.minus(aside), right.plus(aside), left.plus(aside)));
    }
}
