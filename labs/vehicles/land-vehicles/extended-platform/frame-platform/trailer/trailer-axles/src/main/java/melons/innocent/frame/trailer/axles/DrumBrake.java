package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Coil;
import melons.innocent.frame.axles.Turned;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A drum brake: an iron drum that goes round with the wheel, and in it two shoes, one over the axle and one under,
 * each hinged on a pin ahead of the axle and pushed out behind it by a cam between their ends, on a plate on the axle
 * that carries the pins and the cam. In centimetres, from the middle of what its shoes are lined with.
 *
 * @param round how far round the drum is inside
 * @param wide  how wide its shoes are
 * @param cam   the cam between them
 */
record DrumBrake(double round, double wide, BrakeCam cam) {

    static final double SHEET = 0.6;
    /** Where the pins the shoes are hinged on are, ahead of the axle and over it or under, and how far round. */
    static final double PIN_AHEAD = 14.6;
    static final double PIN_UP = 3.6;
    private static final double PIN = 1.6;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int ROUND = 32;
    private static final int FINE = 96;
    /** What a shoe is lined with: how thick, how far off the drum, and where round the axle its two halves are. */
    private static final double LINED = 1.85;
    private static final double OFF = 0.1;
    private static final double[][] LINING = {{24, 86}, {94, 156}};
    private static final double SEAM = 0.03;
    /** A shoe's two webs: how far each way of its middle, how thick, and where round the axle they begin and end. */
    private static final double WEB = 2.4;
    private static final double THICK = 0.8;
    private static final double FROM = 5;
    private static final double TO = 172;
    /** What its spring is hooked on: how far behind the axle and over it, and how far out of its middle. */
    private static final double HOOK_BEHIND = 11.5;
    private static final double HOOK_UP = 7.6;
    private static final double HOOK_OUT = 3.9;
    private static final double HOOK = 0.5;
    /** The plate on the axle: how far in of the shoes' middle its near side is, and how thick it is. */
    private static final double PLATE = 3.2;
    private static final double PLATE_THICK = 1.6;

    /** A trailer's: 16.5 inches round and 7 wide, as listed; the rest chosen, near what such brakes are. */
    DrumBrake() {
        this(20.955, 17.78, new BrakeCam());
    }

    /**
     * Its drum, on studs {@code on} a hub on a wheel whose middle is {@code at}: from its face, which that wheel lies
     * on, to its open end, {@code deep} behind.
     */
    Mesh drum(final Vec3 at, final IdleHub on, final double deep) {
        final double face = on.drum();
        final double back = on.by().face();
        final double open = face - deep;
        final Outlines outlines = new Outlines(FINE);
        final List<List<Spot>> holes = new ArrayList<>(List.of(outlines.circle(new Spot(0, 0), on.step() + 0.05)));
        for (int k = 0; k < on.by().studs(); k++) {
            final double turn = 2 * Math.PI * k / on.by().studs();
            holes.add(new Outlines(16).circle(new Spot(on.by().circle() / 2 * Math.sin(turn), on.by().circle() / 2
                    * Math.cos(turn)), 1.27));
        }
        final double edge = on.by().flange() + 0.3;
        return new Shapes(FINE).joined(List.of(new Plate(outlines.circle(new Spot(0, 0), edge + 0.2), holes,
                at.plus(ACROSS.times((face + back) / 2)), AHEAD, UP, face - back).mesh(),
                new Turned(List.of(new Spot(open, round + 0.4), new Spot(open + 0.6, round), new Spot(back - 5.8,
                        round), new Spot(back - 1.9, round - 1.3), new Spot(back, edge), new Spot(face, edge),
                        new Spot(face - 1.7, round - 0.3), new Spot(back - 3.8, round + 1.7),
                        new Spot(open + 3.2, round + 1.7), new Spot(open + 3.2, round + 2.6),
                        new Spot(open, round + 2.6)), at, FINE).mesh()));
    }

    /** A shoe about {@code at}, the one over the axle if {@code over}, with its roller and what its spring hooks on. */
    Mesh shoe(final Vec3 at, final boolean over) {
        final int up = over ? 1 : -1;
        final Shapes shapes = new Shapes(ROUND);
        final double under = tabled() - SHEET;
        final List<Mesh> made = new ArrayList<>(List.of(shapes.band(at, under, SHEET, wide - 0.2, over ? 14 : 194,
                over ? 166 : 346)));
        final Vec3 roller = at.plus(cam.roller(up));
        final Vec3 hook = at.plus(new Vec3(0, up * HOOK_UP, -HOOK_BEHIND));
        for (final int side : List.of(1, -1)) {
            made.add(new Plate(turned(web(under + 0.05), up), List.of(new Outlines(ROUND).circle(new Spot(PIN_AHEAD,
                    up * PIN_UP), PIN + 0.04)), at.plus(ACROSS.times(side * WEB)), AHEAD, UP, THICK).mesh());
        }
        final double web = WEB + THICK / 2;
        made.add(shapes.drum(roller.minus(ACROSS.times(web + 0.4)), roller.plus(ACROSS.times(web + 0.4)), 0.8));
        made.add(shapes.drum(roller.minus(ACROSS.times(WEB - THICK / 2 - 0.05)),
                roller.plus(ACROSS.times(WEB - THICK / 2 - 0.05)), BrakeCam.ROLLER));
        made.add(shapes.drum(hook.plus(ACROSS.times(web - 0.2)), hook.plus(ACROSS.times(HOOK_OUT + 1.3)), HOOK));
        return shapes.joined(made);
    }

    /** A web's outline: out to the sheet, wide at both ends for its pin and its roller. */
    private List<Spot> web(final double out) {
        final List<Spot> all = new ArrayList<>();
        final int steps = 32;
        for (int k = 0; k <= steps; k++) {
            all.add(polar(FROM + (TO - FROM) * k / steps, out));
        }
        for (int k = steps; k >= 0; k--) {
            final double turn = FROM + (TO - FROM) * k / steps;
            all.add(polar(turn, turn < 30 ? 12.2 : turn > 138 ? 12.9 : 14.8));
        }
        return all;
    }

    /** What the shoe is lined with, in two halves. */
    Mesh lining(final Vec3 at, final boolean over) {
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        for (final double[] half : LINING) {
            made.add(shapes.band(at, tabled() + SEAM, LINED - SEAM, wide, half[0] + (over ? 0 : 180), half[1]
                    + (over ? 0 : 180)));
        }
        return shapes.joined(made);
    }

    /** How far out of the axle a shoe's sheet is, under what it is lined with. */
    double tabled() {
        return round - OFF - LINED;
    }

    /** The plate on an axle's tube {@code tube} round, that carries the pins and the cam, about {@code at}. */
    Mesh plate(final Vec3 at, final double tube) {
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 middle = at.minus(ACROSS.times(PLATE + PLATE_THICK / 2));
        final List<Mesh> made = new ArrayList<>(List.of(new Plate(List.of(new Spot(17.2, -5.6), new Spot(17.2, 5.6),
                new Spot(3, 9.6), new Spot(-8, 8.6), new Spot(-17.9, 2.6), new Spot(-17.9, -2.6), new Spot(-8, -8.6),
                new Spot(3, -9.6)), List.of(new Outlines(48).circle(new Spot(0, 0), tube), new Outlines(ROUND)
                .circle(new Spot(-BrakeCam.BEHIND, 0), BrakeCam.SHAFT + 0.05)), middle, AHEAD, UP, PLATE_THICK).mesh(),
                new Sleeve(middle.minus(ACROSS.times(1.8)).minus(AHEAD.times(BrakeCam.BEHIND)), ACROSS, 2.2,
                        BrakeCam.SHAFT + 0.8, BrakeCam.SHAFT + 0.05, ROUND).mesh()));
        for (final int up : List.of(1, -1)) {
            final Vec3 pin = pin(at, up > 0);
            final double web = WEB + THICK / 2;
            made.add(shapes.drum(pin.minus(ACROSS.times(PLATE + 0.5)), pin.plus(ACROSS.times(web + 0.1)), PIN));
            made.add(shapes.drum(pin.plus(ACROSS.times(web + 0.05)), pin.plus(ACROSS.times(web + 0.6)), PIN + 0.3));
        }
        return shapes.joined(made);
    }

    /** The middle of the plate's near side; of the pin of one shoe; of the hook on it. */
    Vec3 plated(final Vec3 at) {
        return at.minus(ACROSS.times(PLATE));
    }

    Vec3 pin(final Vec3 at, final boolean over) {
        return at.plus(new Vec3(0, over ? PIN_UP : -PIN_UP, PIN_AHEAD));
    }

    Vec3 hook(final Vec3 at, final boolean over) {
        return at.plus(new Vec3(HOOK_OUT, over ? HOOK_UP : -HOOK_UP, -HOOK_BEHIND));
    }

    /** The spring that pulls the shoes in, off the drum. */
    Mesh spring(final Vec3 at) {
        final Vec3 from = hook(at, false).plus(UP.times(HOOK + 0.05));
        final Vec3 to = hook(at, true).minus(UP.times(HOOK + 0.05));
        return new Coil(from, to, 1, 0.18, 16).mesh(new Shapes(12));
    }

    /** The outline as it is over the axle, or under it. */
    private List<Spot> turned(final List<Spot> over, final int up) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k < over.size(); k++) {
            final Spot at = over.get(up > 0 ? k : over.size() - 1 - k);
            all.add(new Spot(at.u(), up * at.v()));
        }
        return all;
    }

    private Spot polar(final double degrees, final double out) {
        return new Spot(out * Math.cos(Math.toRadians(degrees)), out * Math.sin(Math.toRadians(degrees)));
    }
}
