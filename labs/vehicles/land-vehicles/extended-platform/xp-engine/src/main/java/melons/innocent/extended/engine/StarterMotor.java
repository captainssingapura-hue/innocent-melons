package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Toothed;

import java.util.ArrayList;
import java.util.List;

/**
 * What turns an engine over to start it: a motor, bolted by a flange with an ear either side to the front of what the
 * flywheel turns in, its small gear out behind on its nose; and beside it the switch that pushes that gear into the
 * flywheel's ring. It is drawn at rest, the gear short of the ring. The motor is a shell as heavy as what is in it.
 *
 * @param motor  its motor: how far round, and how long
 * @param wall   how thick that is drawn, round and at its ends
 * @param beside the switch: how far round, and how long
 * @param pilot  what of its nose fits the hole it is put in: how far round, and how long
 * @param shaft  how far round what its gear slides on is
 * @param ears   what it is bolted by
 * @param gear   its gear
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 */
public record StarterMotor(Spot motor, double wall, Spot beside, Spot pilot, double shaft, Ears ears, Gear gear,
                           int round, Made made) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    public StarterMotor {
        if (wall >= motor.u() || ears.out() - ears.hole() <= pilot.u() || gear.reach() >= pilot.u()) {
            throw new IllegalArgumentException("a gear of " + gear + " through a nose of " + pilot);
        }
    }

    /**
     * What it is bolted by.
     *
     * @param out    how far from its middle each bolt is
     * @param hole   how far round the hole for that is
     * @param radius how far round the ear is
     * @param thick  how thick its flange is
     */
    public record Ears(double out, double hole, double radius, double thick) {
    }

    /**
     * Its gear.
     *
     * @param teeth  how many teeth
     * @param module how far across it is for each
     * @param wide   how wide it is
     * @param end    how far from the flange its end is, at rest
     */
    public record Gear(int teeth, double module, double wide, double end) {

        /** How far round it is over its teeth. */
        public double reach() {
            return (teeth + 2) * module / 2;
        }
    }

    /** How far its middle is from an engine's own line, its gear in {@code ring}. */
    public double from(final StarterRing ring) {
        return (ring.teeth() + gear.teeth()) * ring.module() / 2;
    }

    /**
     * It, called {@code name}, its flange's rear {@code face} along the engine, about the line through {@code at}, its
     * switch {@code up} from that. Its points: where it is bolted, and its gear's middle.
     */
    public Part part(final String name, final Spot at, final double face, final Spot up) {
        final Shapes shapes = new Shapes(round);
        final double front = face + ears.thick();
        final double end = front + motor.v();
        final double away = motor.u() + beside.u();
        final Spot switched = new Spot(at.u() + up.u() * away, at.v() + up.v() * away);
        final double geared = face - gear.end();
        final List<Mesh> forms = new ArrayList<>(List.of(flange(at, up, switched, face),
                new Sleeve(on(at, (front + end) / 2), ALONG, motor.v() - 2 * wall, motor.u(), motor.u() - wall, round)
                        .mesh(),
                shapes.drum(on(at, front), on(at, front + wall), motor.u()),
                shapes.drum(on(at, end - wall), on(at, end), motor.u()),
                shapes.drum(on(switched, front), on(switched, front + beside.v()), beside.u()),
                shapes.drum(on(at, face - pilot.v()), on(at, face), pilot.u()),
                shapes.drum(on(at, geared), on(at, face - pilot.v()), shaft),
                new Toothed(gear.teeth(), gear.module(), 0, 0.02, shaft, round).mesh(on(at, 0), new Vec3(1, 0, 0),
                        new Vec3(0, 1, 0), geared, geared + gear.wide(), 0)));
        return new Part(name, Group.ENGINE, false, List.of(new Point("flange", on(at, face)),
                new Point("gear", on(at, geared + gear.wide() / 2))), shapes.joined(forms), made)
                .as(new EngineParts.StarterMotor());
    }

    /** Its flange: round its nose, out to the ears square to {@code up}, and under its switch. */
    private Mesh flange(final Spot at, final Spot up, final Spot switched, final double face) {
        final Outlines outlines = new Outlines(round);
        final List<Spot> all = new ArrayList<>(outlines.circle(at, motor.u()));
        all.addAll(outlines.circle(switched, beside.u()));
        final List<List<Spot>> holes = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final Spot ear = new Spot(at.u() - side * up.v() * ears.out(), at.v() + side * up.u() * ears.out());
            all.addAll(outlines.circle(ear, ears.radius()));
            holes.add(new Outlines(12).circle(ear, ears.hole()));
        }
        return new Plate(new Hull(all).outline(), holes, new Vec3(0, 0, face + ears.thick() / 2),
                new Vec3(1, 0, 0), new Vec3(0, 1, 0), ears.thick()).mesh();
    }

    private Vec3 on(final Spot at, final double along) {
        return new Vec3(at.u(), at.v(), along);
    }
}
