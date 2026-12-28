package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.frame.axles.Geared;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The case of a truck's first driven axle: as the second's is ({@link GearCase}), with a shaft through it over the
 * gears to the axle behind, so slotted ahead and holed behind for that; a tube round the shaft ahead of it and a
 * bearing's boss behind; and ahead of its nose a flat case round the two gears that take the turning down to its
 * pinion, and the divider before those.
 *
 * @param in     where its gears are
 * @param line   how far to the pinion's side of the middle the shaft through is
 * @param shapes what it is shaped with
 */
record ThroughCase(Geared in, double line, Shapes shapes) {

    /** How far round the hole for the shaft is, and how far to each side the case is made to go round it. */
    private static final double HOLE = 2.6;
    private static final double STRIP = 3.6;
    /** Where the tube round it begins, and how far round that is. */
    private static final double TUBE = 17;
    /** How far ahead what boxes it in begins. */
    private static final double BEGUN = 12.5;
    private static final double TUBE_OUT = 4.2;
    private static final double TUBE_IN = 3.2;
    /** The flat case: where its back is, how deep it is outside, and how far round each gear it is, inside. */
    private static final double BACK = 32.5;
    private static final double DEEP = 12.1;
    private static final double ROOM = 10.2;
    private static final double SHEET = 1.1;
    private static final int HALF = 16;
    /** How far behind its cover the boss behind reaches. */
    private static final double BOSS = 4.3;

    /** Its forms. */
    List<Mesh> forms() {
        final GearCase as = new GearCase(in, shapes);
        final List<Mesh> made = new ArrayList<>(as.open());
        final double half = in.housing().side() - GearCase.WALL + 0.01;
        for (final int side : List.of(1, -1)) {
            made.add(as.drawn(as.outline(), List.of(), side * (half + STRIP) / 2, half - STRIP));
        }
        made.addAll(slotted(as));
        made.addAll(boxed(as));
        made.addAll(cover(as));
        made.add(tube(TUBE, BACK + 0.1, TUBE_OUT, TUBE_IN));
        made.addAll(flat());
        return made;
    }

    /** Where the shaft through comes out behind. */
    double behind() {
        return new GearCase(in, shapes).face() - 2.7 - BOSS;
    }

    /** Where the shaft into the divider comes out ahead. */
    double ahead() {
        return BACK + DEEP + 2;
    }

    /** The middle of its band, left open where the shaft comes in ahead and holed where it goes out behind. */
    private List<Mesh> slotted(final GearCase as) {
        final List<Spot> outside = as.round(0);
        final List<Spot> inside = as.round(GearCase.WALL);
        final double wide = 2 * STRIP + 0.02;
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k + 1 < outside.size(); k++) {
            final Spot a = outside.get(k);
            final Spot b = outside.get(k + 1);
            final List<Spot> round = List.of(a, b, inside.get(k + 1), inside.get(k));
            if (Math.abs(a.u() - b.u()) < 1e-9) {
                final double low = Math.min(a.v(), b.v());
                final double high = Math.max(a.v(), b.v());
                made.add(new Plate(List.of(new Spot(-wide / 2, low), new Spot(wide / 2, low), new Spot(wide / 2, high),
                        new Spot(-wide / 2, high)), List.of(hole(HOLE)), in.at(a.u() + GearCase.WALL / 2, 0, 0),
                        new Vec3(1, 0, 0), side(), GearCase.WALL).mesh());
            } else if (a.u() < 0 || round.stream().allMatch(s -> s.v() > line + TUBE_IN)
                    || round.stream().allMatch(s -> s.v() < line - TUBE_IN)) {
                made.add(as.drawn(round, List.of(), 0, wide));
            }
        }
        return made;
    }

    /** What closes the slot ahead: two sides and a roof out from the band, and a face the tube comes in by. */
    private List<Mesh> boxed(final GearCase as) {
        final double low = in.housing().pinion() - as.nose() + 0.1;
        final double high = line - TUBE_OUT - 1;
        final double front = as.back() + GearCase.WALL;
        final double wide = STRIP + SHEET;
        final List<Spot> cheek = List.of(new Spot(BEGUN, low), new Spot(front, low), new Spot(front, high),
                new Spot(BEGUN, high));
        return List.of(as.drawn(cheek, List.of(), wide - SHEET / 2, SHEET),
                as.drawn(cheek, List.of(), SHEET / 2 - wide, SHEET),
                as.drawn(List.of(new Spot(BEGUN, high + SHEET), new Spot(front, high + SHEET), new Spot(front, high),
                        new Spot(BEGUN, high)), List.of(), 0, 2 * STRIP + 0.1),
                new Plate(List.of(new Spot(-STRIP - 0.05, low), new Spot(STRIP + 0.05, low),
                        new Spot(STRIP + 0.05, high + SHEET / 2), new Spot(-STRIP - 0.05, high + SHEET / 2)),
                        List.of(hole(TUBE_IN)), in.at(front - SHEET / 2, 0, 0), new Vec3(1, 0, 0), side(), SHEET)
                        .mesh());
    }

    /** What is bolted on behind, solid and holed for the shaft, and its bearing's boss. */
    private List<Mesh> cover(final GearCase as) {
        final double face = as.face();
        final double big = in.big();
        return List.of(disc(face + 0.05, face - 1.1, 12.2 * big, List.of(hole(9.5), hole(HOLE))),
                disc(face - 1, face - 2.8, 11.2 * big, List.of(hole(9.5), hole(HOLE))),
                shapes.drum(in.at(face - 2.2, 0, 0), in.at(face - 2.8, 0, 0), 9.6),
                tube(behind(), face - 2.7, 5.2, 2.3));
    }

    /** The hole for the shaft; or, as wide as the cover's own, in its middle. */
    private List<Spot> hole(final double reach) {
        return new Outlines(shapes.round()).circle(new Spot(0, reach > TUBE_OUT ? 0 : line), reach);
    }

    private Mesh disc(final double from, final double to, final double reach, final List<List<Spot>> holes) {
        return new Plate(new Outlines(2 * shapes.round()).circle(new Spot(0, 0), reach), holes,
                in.at((from + to) / 2, 0, 0), new Vec3(1, 0, 0), side(), Math.abs(to - from)).mesh();
    }

    /** The case round the gears ahead: its back, its rim and its front, and the bearing's boss on that. */
    private List<Mesh> flat() {
        final double front = BACK + DEEP;
        final double seat = new GearCase(in, shapes).seat();
        final Outlines outlines = new Outlines(shapes.round());
        return List.of(plate(BACK, BACK + SHEET, List.of(
                        outlines.circle(new Spot(0, in.housing().pinion()), seat), hole(TUBE_IN))),
                plate(BACK + SHEET - 0.05, front - SHEET + 0.05, List.of(round(ROOM))),
                plate(front - SHEET, front, List.of(hole(HOLE))),
                tube(front - 0.1, ahead(), 4.6, 2.5));
    }

    private Mesh plate(final double from, final double to, final List<List<Spot>> holes) {
        return new Plate(round(ROOM + SHEET), holes, in.at((from + to) / 2, 0, 0), new Vec3(1, 0, 0), side(), to - from)
                .mesh();
    }

    /** Round both gears, {@code reach} from their middles. */
    private List<Spot> round(final double reach) {
        final List<Spot> spots = new ArrayList<>();
        for (int k = 0; k <= HALF; k++) {
            final double turn = Math.PI * k / HALF;
            spots.add(new Spot(reach * Math.cos(turn), in.housing().pinion() + reach * Math.sin(turn)));
        }
        for (int k = 0; k <= HALF; k++) {
            final double turn = Math.PI + Math.PI * k / HALF;
            spots.add(new Spot(reach * Math.cos(turn), line + reach * Math.sin(turn)));
        }
        return spots;
    }

    private Mesh tube(final double from, final double to, final double outer, final double inner) {
        final Vec3 a = in.at(from, line, 0);
        final Vec3 b = in.at(to, line, 0);
        return new Sleeve(a.plus(b).times(0.5), b.minus(a), b.minus(a).length(), outer, inner, shapes.round()).mesh();
    }

    /** The way to the pinion's side. */
    private Vec3 side() {
        return in.at(0, 1, 0).minus(in.at(0, 0, 0));
    }
}
