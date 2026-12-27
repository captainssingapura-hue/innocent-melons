package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * An engine brake's rocker, on the exhaust rockers' shaft beside one of them: a hub, a fork with a roller for a lobe of
 * its own, and on the other side, over one valve, a cup upside down for the piston its oil pushes out. Where each is
 * along the engine is from its cylinder's middle.
 *
 * @param hub   what is round its shaft: how far round, how wide, and where its middle is along the engine
 * @param cup   what its piston is in
 * @param valve what holds the oil in there: a round boss along the engine
 * @param fork  what its roller is in
 * @param pad   what its spring stands on, across its fork
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record BrakeRocker(Hub hub, Cup cup, Boss valve, Fork fork, Pad pad, int round, Made made) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    /** What is round its shaft: how far round, how far round its hole, how wide, and where along. */
    public record Hub(double radius, double hole, double wide, double along) {
    }

    /**
     * What its piston is in, open below.
     *
     * @param along where it is
     * @param outer how far round it is
     * @param inner how far round inside
     * @param deep  how deep that is
     * @param high  how high it all is
     * @param hole  how far round the hole for its screw is, in its top
     * @param arm   the arm to it: how far round its end is, and how thick it is
     */
    public record Cup(double along, double outer, double inner, double deep, double high, double hole, Spot arm) {
    }

    /** A round boss: how far from the cup's middle it is, how far round, and from where to where along. */
    public record Boss(double off, double radius, Spot along) {
    }

    /**
     * What its roller is in.
     *
     * @param along  where the roller's middle is
     * @param radius how far round its two plates end
     * @param plate  how far either side their middles are, and how thick they are
     * @param roller how far round the roller is, and how wide
     * @param pin    how far round what that turns on is
     */
    public record Fork(double along, double radius, Spot plate, Spot roller, double pin) {
    }

    /** What its spring stands on: how far out from its shaft and how far under that its top is; across and up. */
    public record Pad(Spot at, Spot size) {
    }

    /**
     * It, called {@code name}, a spot of its drawing {@code at}, which runs {@code across} and {@code up}: its shaft at
     * {@code pivot}, its cup's open end at {@code open}, its roller at {@code roller}. Its points: "pivot", and "cup",
     * "screw" and "spring", where those go.
     */
    public Part part(final String name, final Function<Spot, Vec3> at, final Vec3 across, final Vec3 up,
                     final Spot pivot, final Spot open, final Spot roller) {
        final Shapes shapes = new Shapes(round);
        final Vec3 mouth = at.apply(open).plus(ALONG.times(cup.along()));
        final Vec3 middle = at.apply(pivot).plus(ALONG.times(hub.along()));
        final Vec3 rolls = at.apply(roller).plus(ALONG.times(fork.along()));
        final Vec3 top = at.apply(new Spot(pivot.u() + pad.at().u(), pivot.v() - pad.at().v()))
                .plus(ALONG.times(fork.along()));
        final Vec3 plane = at.apply(new Spot(0, 0));
        final List<Mesh> forms = new ArrayList<>(List.of(
                new Sleeve(middle, ALONG, hub.wide(), hub.radius(), hub.hole(), round).mesh(),
                new Lathed(mouth, up, List.of(new Spot(0, cup.inner()), new Spot(0, cup.outer()),
                        new Spot(cup.high(), cup.outer()), new Spot(cup.high(), cup.hole()),
                        new Spot(cup.deep(), cup.hole()), new Spot(cup.deep(), cup.inner())), round).mesh()));
        final Spot boss = new Spot(open.u() + valve.off(), open.v() + cup.high() / 2);
        forms.add(arm(pivot, new Spot(open.u() + cup.outer() + cup.arm().u() - 0.8 * (cup.outer() - cup.inner()),
                boss.v()), cup.arm().u(), plane.plus(ALONG.times(cup.along())), across, up, cup.arm().v()));
        forms.add(shapes.drum(at.apply(boss).plus(ALONG.times(valve.along().u())),
                at.apply(boss).plus(ALONG.times(valve.along().v())), valve.radius()));
        for (final int side : List.of(1, -1)) {
            forms.add(arm(pivot, roller, fork.radius(), plane.plus(ALONG.times(fork.along() + side * fork.plate().u())),
                    across, up, fork.plate().v()));
        }
        final Vec3 half = ALONG.times(fork.roller().v() / 2);
        final Vec3 through = ALONG.times(fork.plate().u() + fork.plate().v() / 2);
        forms.add(shapes.drum(rolls.minus(half), rolls.plus(half), fork.roller().u()));
        forms.add(shapes.drum(rolls.minus(through), rolls.plus(through), fork.pin()));
        forms.add(shapes.box(top.minus(up.times(pad.size().v() / 2)), pad.size().u(), pad.size().v(),
                2 * fork.plate().u() + fork.plate().v()));
        return new Part(name, Group.ENGINE, false, List.of(new Point("pivot", middle), new Point("cup", mouth),
                new Point("screw", mouth.plus(up.times(cup.high()))), new Point("spring", top)), shapes.joined(forms),
                made).as(new EngineParts.RockerArmForEngineBrake());
    }

    /** A plate from round its shaft to an end {@code radius} round, its middle in {@code plane}. */
    private Mesh arm(final Spot pivot, final Spot end, final double radius, final Vec3 plane, final Vec3 across,
                     final Vec3 up, final double thick) {
        final Outlines outlines = new Outlines(round);
        final List<Spot> spots = new ArrayList<>(outlines.circle(pivot, hub.radius()));
        spots.addAll(outlines.circle(end, radius));
        return new Plate(new Hull(spots).outline(), List.of(outlines.circle(pivot, hub.hole())), plane, across, up,
                thick).mesh();
    }
}
