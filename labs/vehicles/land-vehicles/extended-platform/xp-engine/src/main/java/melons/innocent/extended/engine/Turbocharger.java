package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Volute;

import java.util.ArrayList;
import java.util.List;

/**
 * What an engine's burnt gas turns to press more air into it: two wheels on one shaft, one for the gas and one for the
 * air, each in a casing like a snail's, and between those what the shaft runs in. The bearings themselves are not
 * drawn.
 *
 * @param turbine    the gas's side
 * @param compressor the air's
 * @param foot       what its gas comes in by, bolted to the manifold
 * @param core       what is between the two
 * @param shaft      what the wheels are on
 * @param round      how many flat sides it is round in
 */
public record Turbocharger(Side turbine, Side compressor, SplitFlange foot, Core core, Shaft shaft, int round) {

    /**
     * One side of it. What of it is turned about the shaft is said from the back of its wheel, so far on toward its
     * nose and so far out.
     *
     * @param wheel  its wheel
     * @param volute what its gas goes round in
     * @param on     how far on from the wheel's back the middle of that is
     * @param turned the rest of its casing, each piece an outline
     * @param made   what its casing is made of
     * @param spun   what its wheel is made of
     */
    public record Side(BladedWheel wheel, Volute volute, double on, List<List<Spot>> turned, Made made, Made spun) {
        public Side {
            turned = turned.stream().map(List::copyOf).toList();
        }
    }

    /**
     * What is between its two sides.
     *
     * @param length from the back of the one wheel to the back of the other
     * @param turned its outline, so far on from the gas's wheel and so far out
     * @param oil    where its oil comes in over it and goes out under it: how far round, and how far out
     * @param made   what it is made of
     */
    public record Core(double length, List<Spot> turned, Spot oil, Made made) {
        public Core {
            turned = List.copyOf(turned);
        }
    }

    /**
     * What its wheels are on.
     *
     * @param radius how far round it is from the gas's wheel, which it is one piece with, to the air's
     * @param thin   how far round it is through that
     * @param nut    what holds that on: how far round, and how high
     */
    public record Shaft(double radius, double thin, Spot nut) {
    }

    /**
     * It, its parts' names beginning with {@code called}, its foot at {@code at}, its gas going {@code in} there, its
     * shaft {@code up} from that and running {@code ahead} from the gas's side to the air's; what is {@code over} it
     * where its oil comes in, that going out under it, and the air going out on its under side as its wheels turn.
     */
    public Built placed(final String called, final Vec3 at, final Vec3 in, final Vec3 up, final Vec3 ahead,
                        final Vec3 over) {
        final Vec3 middle = at.plus(up.times(turbine.volute().out(0))).plus(in.times(turbine.volute().lead()));
        final Vec3 hot = middle.plus(ahead.times(turbine.on()));
        final Vec3 cold = hot.plus(ahead.times(core.length()));
        final Vec3 pressed = cold.plus(ahead.times(compressor.on()));
        final Part gas = gas(called, at, middle, hot, in, up, ahead);
        final Part between = between(called, hot, cold, over, ahead);
        final Part air = air(called, cold, pressed, over.times(-1), in.times(over.dot(up))
                .minus(up.times(over.dot(in))), ahead);
        final Part turning = turning(called, hot, cold, ahead);
        final Part wheel = new Part(called + " compressor wheel", Group.ENGINE, false,
                List.of(new Point("shaft", cold)), compressor.wheel().mesh(cold, ahead), compressor.spun())
                .as(new AirAndFuel.CompressorWheel());
        return new Built(gas, List.of(gas, between, air, turning, wheel), List.of(
                on(gas, "core", between, "gas", Joining.BOLTED), on(between, "air", air, "core", Joining.BOLTED),
                on(between, "shaft", turning, "shaft", Joining.HINGE),
                on(turning, "wheel", wheel, "shaft", Joining.SEATED)));
    }

    /**
     * It, put together.
     *
     * @param casing what is bolted to the manifold
     * @param parts  all its parts
     * @param joined how they are joined
     */
    public record Built(Part casing, List<Part> parts, List<Connection> joined) {
        public Built {
            parts = List.copyOf(parts);
            joined = List.copyOf(joined);
        }
    }

    /** What its gas goes round in, its foot, and what is between the two streams until they are round the wheel. */
    private Part gas(final String called, final Vec3 at, final Vec3 middle, final Vec3 hot, final Vec3 in,
                     final Vec3 up, final Vec3 ahead) {
        final List<Mesh> made = new ArrayList<>(cast(turbine, hot, ahead.times(-1)));
        made.add(turbine.volute().mesh(middle, up.times(-1), in));
        made.add(foot.plate(at.plus(in.times(foot.thick() / 2)), ahead, up));
        for (int k = 0; k + 1 < foot.wides().size(); k++) {
            final double off = foot.middle(k) + (foot.wides().get(k) + foot.apart()) / 2;
            made.add(divider(at.plus(ahead.times(off)), in, up, ahead));
        }
        final double end = turbine.turned().stream().flatMap(List::stream).mapToDouble(Spot::u).max().orElseThrow();
        return new Part(called + " turbine housing", Group.ENGINE, false, List.of(new Point("manifold", at),
                new Point("core", hot), new Point("out", hot.minus(ahead.times(end)))),
                new Shapes(round).joined(made), turbine.made()).as(new AirAndFuel.TurbineHousing());
    }

    /** What keeps two streams apart from the foot on, its middle at {@code at} there. */
    private Mesh divider(final Vec3 at, final Vec3 in, final Vec3 up, final Vec3 ahead) {
        final double run = turbine.volute().lead() - foot.thick();
        final double wide = foot.apart() / 2;
        final double tall = foot.high() / 2;
        return new Plate(List.of(new Spot(-wide, -tall), new Spot(wide, -tall), new Spot(wide, tall),
                new Spot(-wide, tall)), List.of(), at.plus(in.times(foot.thick() + run / 2)), ahead, up, run).mesh();
    }

    private Part between(final String called, final Vec3 hot, final Vec3 cold, final Vec3 up, final Vec3 ahead) {
        final Vec3 half = hot.plus(ahead.times(core.length() / 2));
        final double waist = core.turned().stream().filter(s -> s.v() > shaft.radius() + 0.5).mapToDouble(Spot::v)
                .min().orElseThrow();
        final Shapes shapes = new Shapes(round);
        final List<Mesh> made = new ArrayList<>(List.of(new Lathed(hot, ahead, core.turned(), round).mesh()));
        for (final int side : List.of(1, -1)) {
            made.add(shapes.drum(half.plus(up.times(side * (waist - 0.2))), half.plus(up.times(side * core.oil().v())),
                    core.oil().u()));
        }
        return new Part(called + " bearing housing", Group.ENGINE, false, List.of(new Point("gas", hot),
                new Point("air", cold), new Point("shaft", half), new Point("oil in", half.plus(up.times(
                core.oil().v()))), new Point("oil out", half.minus(up.times(core.oil().v())))), shapes.joined(made),
                core.made()).as(new AirAndFuel.BearingHousing());
    }

    /** What its air goes round in, going out {@code under} its shaft the way {@code out}. */
    private Part air(final String called, final Vec3 cold, final Vec3 pressed, final Vec3 under, final Vec3 out,
                     final Vec3 ahead) {
        final List<Mesh> made = new ArrayList<>(cast(compressor, cold, ahead));
        made.add(compressor.volute().mesh(pressed, under, out.times(-1)));
        final double end = compressor.turned().stream().flatMap(List::stream).mapToDouble(Spot::u).max()
                .orElseThrow();
        return new Part(called + " compressor cover", Group.ENGINE, false, List.of(new Point("core", cold),
                new Point("in", cold.plus(ahead.times(end))),
                new Point("out", compressor.volute().mouth(pressed, under, out.times(-1)))),
                new Shapes(round).joined(made), compressor.made()).as(new AirAndFuel.CompressorCover());
    }

    /** The gas's wheel and its shaft, one piece, and the nut on that. */
    private Part turning(final String called, final Vec3 hot, final Vec3 cold, final Vec3 ahead) {
        final Shapes shapes = new Shapes(round);
        final Vec3 nose = cold.plus(ahead.times(compressor.wheel().nose()));
        final List<Mesh> made = List.of(turbine.wheel().mesh(hot, ahead.times(-1)),
                shapes.drum(hot.minus(ahead.times(turbine.wheel().nose())), cold, shaft.radius()),
                shapes.drum(cold, nose, shaft.thin()),
                shapes.drum(nose, nose.plus(ahead.times(shaft.nut().v())), shaft.nut().u()));
        return new Part(called + " turbine wheel", Group.ENGINE, false, List.of(new Point("shaft",
                hot.plus(ahead.times(core.length() / 2))), new Point("wheel", cold)), shapes.joined(made),
                turbine.spun()).as(new AirAndFuel.TurbineWheel());
    }

    private List<Mesh> cast(final Side side, final Vec3 from, final Vec3 way) {
        return side.turned().stream().map(outline -> new Lathed(from, way, outline, round).mesh()).toList();
    }

    private Connection on(final Part carrier, final String at, final Part carried, final String to,
                          final Joining how) {
        return new Connection(carried.name() + " on " + carrier.name(), carrier, at, carried, to, how);
    }
}
