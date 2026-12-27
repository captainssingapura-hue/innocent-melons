package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What an engine's burnt gas is cooled in before some of it is breathed again: a long box with a bundle of thin tubes
 * in it from one plate to another, the gas through those and the engine's water round them; the box narrowing behind to
 * where the gas comes in, and in front bent to one side to where it goes out.
 *
 * @param inside its box inside, across and up
 * @param length how long that is
 * @param wall   how thick its wall is
 * @param in     where its gas comes in, behind
 * @param out    where that goes out, to one side in front
 * @param tubes  its tubes
 * @param joint  how what brings the gas is held to it
 * @param round  how many points round it is drawn in
 * @param made   what it is made of
 */
public record GasCooler(Section inside, double length, double wall, End in, End out, Tubes tubes, BandJoint joint,
                        int round, Made made) {

    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * Where gas comes in or goes out.
     *
     * @param radius how far round it is inside
     * @param past   how far past the box its middle is
     * @param over   how far over the box's middle
     * @param aside  how far to the side
     */
    public record End(double radius, double past, double over, double aside) {
        private Section section() {
            return new Section(2 * radius);
        }
    }

    /**
     * Its tubes, in rows.
     *
     * @param across how many side by side
     * @param high   how many one over another
     * @param apart  how far from the middle of one to the next
     * @param tube   how far round one is outside, and how thick its wall
     * @param plate  how thick what they end in is
     * @param round  how many flat sides they are round in
     */
    public record Tubes(int across, int high, double apart, Spot tube, double plate, int round) {
        private List<Spot> places() {
            final List<Spot> all = new ArrayList<>();
            for (int i = 0; i < across; i++) {
                for (int k = 0; k < high; k++) {
                    all.add(new Spot((i - (across - 1) / 2.0) * apart, (k - (high - 1) / 2.0) * apart));
                }
            }
            return all;
        }
    }

    /** How far from its middle its side is, and its top. */
    public Spot half() {
        return new Spot(inside.wide() / 2 + wall, inside.high() / 2 + wall);
    }

    /**
     * It, called {@code name}, the middle of its box's rear end at {@code from}, running {@code ahead}, its gas out to
     * the side {@code aside}. Its points: where the gas comes in and goes out; and on that side, where the water does,
     * so far along each as {@code water} says.
     */
    public Part part(final String name, final Vec3 from, final Vec3 ahead, final Vec3 aside, final List<Double> water) {
        final Vec3 entry = from.minus(ahead.times(in.past())).plus(UP.times(in.over()));
        final Vec3 front = from.plus(ahead.times(length));
        final Vec3 exit = front.plus(ahead.times(out.past())).plus(UP.times(out.over())).plus(aside.times(out.aside()));
        final Vec3 slant = ahead.plus(aside).unit();
        final Section round = out.section();
        final List<Mesh> forms = new ArrayList<>(List.of(new Duct(List.of(on(entry, ahead, in.section()),
                on(entry.plus(ahead.times(in.past() * 0.25)), ahead, in.section()),
                on(from.minus(ahead.times(in.past() * 0.3)).plus(UP.times(in.over() * 0.15)), ahead,
                        in.section().toward(inside, 0.92)),
                on(from, ahead, inside), on(front, ahead, inside),
                on(front.plus(ahead.times(out.past() * 0.7)).plus(aside.times(out.aside() * 0.15))
                        .plus(UP.times(out.over() * 0.6)), slant, inside.toward(round, 0.6)),
                on(exit.minus(aside.times(out.aside() * 0.4)), aside, round), on(exit, aside, round)), this.round)
                .mesh(), joint.rim(entry, ahead, in.radius() + wall)));
        forms.addAll(bundle(from, front, ahead));
        final List<Point> points = new ArrayList<>(List.of(new Point("in", entry), new Point("out", exit)));
        for (int k = 0; k < water.size(); k++) {
            points.add(new Point("water " + (k + 1), from.plus(ahead.times(water.get(k)))
                    .plus(aside.times(half().u()))));
        }
        return new Part(name, Group.EXHAUST, false, points, new Shapes(this.round).joined(forms), made)
                .as(new AirAndFuel.GasCooler());
    }

    private Duct.Station on(final Vec3 at, final Vec3 way, final Section section) {
        return new Duct.Station(at, UP.cross(way), UP, section, wall);
    }

    /** Its tubes and the two plates they end in. */
    private List<Mesh> bundle(final Vec3 from, final Vec3 to, final Vec3 ahead) {
        final Outlines outlines = new Outlines(tubes.round());
        final Vec3 across = UP.cross(ahead);
        final List<Mesh> forms = new ArrayList<>();
        for (final Vec3 at : List.of(from.plus(ahead.times(tubes.plate() / 2)),
                to.minus(ahead.times(tubes.plate() / 2)))) {
            forms.add(new Plate(inside.outline(round, 0), tubes.places().stream().map(p -> outlines.circle(p,
                    tubes.tube().u())).toList(), at, across, UP, tubes.plate()).mesh());
        }
        final Vec3 middle = from.plus(to).times(0.5);
        for (final Spot place : tubes.places()) {
            forms.add(new Sleeve(middle.plus(across.times(place.u())).plus(UP.times(place.v())), ahead, length,
                    tubes.tube().u(), tubes.tube().u() - tubes.tube().v(), tubes.round()).mesh());
        }
        return forms;
    }
}
