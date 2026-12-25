package melons.innocent.frame.diesel;

import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Inset;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Toothed;
import melons.innocent.vehiclelab.forms.Trimmed;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What goes round a diesel's gears behind its block, seen from ahead: a wall as far from them as its figures say, in
 * two pieces that part level with the block's top. The lower goes round the block's own end too, and the plate that
 * closes it ahead is cut to it; the upper goes round what turns the camshafts, behind the head.
 *
 * @param layout where its gears are
 */
record GearRound(GearLayout layout) {

    private static final int ROUND = 48;

    /** The lower's outside, round to the left. */
    List<Spot> lower() {
        final Casting.Sides sides = layout.plan().figures().casting().sides();
        final List<Spot> spots = new ArrayList<>(corners());
        for (final int side : List.of(1, -1)) {
            spots.add(new Spot(side * sides.skirt(), -sides.foot()));
            spots.add(new Spot(side * sides.skirt(), sides.shoulder()));
        }
        List.of(layout.crank(), layout.oil(), layout.first(), layout.compressor(), layout.second(), layout.fuel(),
                layout.third()).forEach(gear -> spots.addAll(round(gear)));
        return new Trimmed(new Hull(spots).outline(), new Spot(0, parting()), new Spot(-1, 0)).left();
    }

    /** The upper's. */
    List<Spot> upper() {
        final List<Spot> spots = new ArrayList<>(corners());
        List.of(layout.fifth(), layout.camshaft(true), layout.camshaft(false))
                .forEach(gear -> spots.addAll(round(gear)));
        return new Trimmed(new Hull(spots).outline(), new Spot(0, parting()), new Spot(1, 0)).left();
    }

    /** The inside of either. */
    List<Spot> inside(final List<Spot> outline) {
        return new Inset(outline, layout.gears().plate().wall()).drawn();
    }

    /**
     * Either's wall as one outline, cut through where the two part, {@code half} either side of the middle, for the
     * gear that reaches from one into the other.
     */
    List<Spot> parted(final List<Spot> outline, final double half) {
        final int count = outline.size();
        int first = 0;
        while (!level(outline.get(first)) || !level(outline.get((first + 1) % count))) {
            first++;
        }
        final double way = Math.signum(outline.get((first + 1) % count).u() - outline.get(first).u());
        final List<Spot> out = new ArrayList<>(outline);
        final List<Spot> in = new ArrayList<>(inside(outline));
        Collections.rotate(out, -(first + 1));
        Collections.rotate(in, -(first + 1));
        final double inner = in.getFirst().v();
        final List<Spot> all = new ArrayList<>(List.of(new Spot(way * half, parting())));
        all.addAll(out);
        all.addAll(List.of(new Spot(-way * half, parting()), new Spot(-way * half, inner)));
        all.addAll(in.reversed());
        all.add(new Spot(way * half, inner));
        return all;
    }

    /** How high the two part. */
    double parting() {
        return layout.plan().figures().deck();
    }

    private boolean level(final Spot spot) {
        return Math.abs(spot.v() - parting()) < 1e-6;
    }

    private List<Spot> corners() {
        final double half = layout.plan().figures().casting().sides().half();
        return List.of(new Spot(half, parting()), new Spot(-half, parting()));
    }

    private List<Spot> round(final Gearing gear) {
        final GearFigures.Backing plate = layout.gears().plate();
        final double tip = new Toothed(gear.teeth(), gear.cut().module(), 0, 0, gear.cut().module(), ROUND).tip();
        return new Outlines(ROUND).circle(gear.at(), tip + plate.clear() + plate.wall());
    }
}
