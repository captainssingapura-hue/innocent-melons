package melons.innocent.frame.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.gearbox.CastCase;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a gearbox's castings have on them besides their skins, rims and walls: what they are bolted to the engine and to
 * each other by, what holds the gearbox, and what closes the hole for a power take-off.
 *
 * @param cases its castings
 */
record CaseEnds(GearboxFigures.Cases cases) {

    private static final int BELL_BOLTS = 12;

    /** One of the pads its housing is held by, on its right if {@code side} is one, on its left if less. */
    Mesh pad(final int side) {
        final GearboxFigures.Pads pads = cases.pads();
        return new Shapes(4).box(new Vec3(side * (pads.out().u() + pads.out().v()) / 2, 0,
                -(pads.along().u() + pads.along().v()) / 2), pads.out().v() - pads.out().u(), pads.high(),
                pads.along().v() - pads.along().u());
    }

    /** What the housing is bolted to the engine by: to the standard's ring of bolts, not a wall's way out from it. */
    Mesh belled() {
        final Outlines round = new Outlines(72);
        final List<List<Spot>> holes = new ArrayList<>(List.of(round.circle(new Spot(0, 0),
                cases.front().outline(0, 0).getFirst().u())));
        for (int i = 0; i < BELL_BOLTS; i++) {
            final double turn = 2 * Math.PI * (i + 0.5) / BELL_BOLTS;
            holes.add(new Outlines(12).circle(new Spot(26.51 * Math.cos(turn), 26.51 * Math.sin(turn)), 0.595));
        }
        return new Plate(round.circle(new Spot(0, 0), 27.6), holes, new Vec3(0, 0, -0.7),
                new Vec3(1, 0, 0), new Vec3(0, 1, 0), 1.4).mesh();
    }

    /** What the range case is bolted by, as large as the main case's end. */
    Mesh plated() {
        final CastCase main = cases.main();
        final CastCase.Rim rim = cases.plate().rim();
        final double end = main.places().getLast().at();
        final List<List<Spot>> holes = new ArrayList<>(List.of(cases.rear().outline(rim.from(), 0)));
        main.bolted(new CastCase.Rim(end, end, rim.out(), rim.bolts()))
                .forEach(b -> holes.add(new Outlines(12).circle(b, rim.bolts().radius())));
        return new Plate(main.outline(end, rim.out()), holes, new Vec3(0, 0,
                -(rim.from() + rim.to()) / 2), new Vec3(1, 0, 0),
                new Vec3(0, 1, 0), rim.to() - rim.from()).mesh();
    }

    /** What closes the hole for a power take-off, its middle at {@code middle} ahead. */
    Mesh cover(final double middle) {
        final double wide = cases.wide().u();
        final double thick = cases.wide().v();
        final double long1 = cases.take().v() - cases.take().u();
        final Shapes shapes = new Shapes(6);
        final List<Mesh> all = new ArrayList<>(List.of(shapes.box(new Vec3(0, cases.under() - thick / 2, middle), wide,
                thick, long1)));
        for (final double x : new double[] {-1, -1.0 / 3, 1.0 / 3, 1}) {
            for (final int z : new int[] {-1, 1}) {
                final Vec3 head = new Vec3(x * (wide / 2 - 1.2), cases.under() - thick, middle + z * (long1 / 2 - 1.2));
                all.add(shapes.drum(head, head.minus(new Vec3(0, 0.7, 0)), 0.9));
            }
        }
        return shapes.joined(all);
    }
}
