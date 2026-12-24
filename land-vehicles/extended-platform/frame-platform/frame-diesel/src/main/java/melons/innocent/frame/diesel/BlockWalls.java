package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A diesel's block's sides: each a wall as long as the block, straight up from the sump's rail past the crank, in over
 * the crankcase to the cylinders and up beside the water to the top; the rail along its foot, bolted to the sump; a
 * rib outside it at every main bearing; and the pad an engine's mount is bolted to.
 *
 * @param figures what the engine is made to
 */
record BlockWalls(DieselFigures figures) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    /** Both, and what is on them. */
    List<Mesh> meshes() {
        final Casting cast = figures.casting();
        final double wide = cast.rib().wide();
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            made.add(along(wall(side), figures.length() / 2, figures.length()));
            made.add(rail(side));
            for (int j = 0; j <= figures.cylinders().count(); j++) {
                final double z = Math.clamp(figures.main(j), wide / 2, figures.length() - wide / 2);
                if (Math.abs(z - cast.pad().ahead()) > cast.pad().half() + wide) {
                    made.add(along(rib(side), z, wide));
                }
            }
            made.add(new Plate(pad(), holes(), mount(side).minus(new Vec3(side * cast.pad().out() / 2, 0, 0)), ALONG,
                    new Vec3(0, 1, 0), cast.pad().out()).mesh());
        }
        return made;
    }

    /** The middle of the pad for a mount on side {@code side}, on its face. */
    Vec3 mount(final int side) {
        final Casting.Pad pad = figures.casting().pad();
        return new Vec3(side * (figures.casting().sides().skirt() + pad.out()), pad.up(), pad.ahead());
    }

    /** How far ahead each bolt of its sump's is, on either side. */
    List<Double> bolts() {
        final int count = (int) Math.floor(figures.length() / figures.casting().rail().pitch());
        final List<Double> all = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            all.add(figures.length() * (i + 0.5) / count);
        }
        return all;
    }

    /** A section across the engine, {@code thick} along it about {@code z}. */
    private Mesh along(final List<Spot> section, final double z, final double thick) {
        return new Plate(section, List.of(), new Vec3(0, 0, z), new Vec3(1, 0, 0), new Vec3(0, 1, 0), thick).mesh();
    }

    private List<Spot> wall(final int side) {
        final Casting.Sides cast = figures.casting().sides();
        final double foot = -cast.foot();
        final double top = figures.deck();
        return List.of(new Spot(side * cast.skirt(), foot), new Spot(side * cast.skirt(), cast.shoulder()),
                new Spot(side * cast.half(), cast.neck()), new Spot(side * cast.half(), top),
                new Spot(side * cast.inner(top), top), new Spot(side * cast.inner(cast.neck()), cast.neck()),
                new Spot(side * cast.inner(cast.shoulder()), cast.shoulder()), new Spot(side * cast.inner(foot), foot));
    }

    private List<Spot> rib(final int side) {
        final Casting.Sides cast = figures.casting().sides();
        final Casting.Rib rib = figures.casting().rib();
        final double foot = figures.casting().rail().thick() - cast.foot();
        return List.of(new Spot(side * cast.skirt(), foot), new Spot(side * (cast.skirt() + rib.out()), foot),
                new Spot(side * (cast.skirt() + rib.out()), cast.shoulder() + rib.out() / 2),
                new Spot(side * (cast.half() + rib.out()), cast.neck() + rib.out() / 2),
                new Spot(side * cast.half(), cast.neck() + rib.over()),
                new Spot(side * cast.half(), cast.neck()), new Spot(side * cast.skirt(), cast.shoulder()));
    }

    private Mesh rail(final int side) {
        final Casting.Rail rail = figures.casting().rail();
        final double in = figures.casting().sides().skirt();
        final double end = figures.length();
        final List<List<Spot>> holes = bolts().stream().map(z -> new Outlines(10)
                .circle(new Spot(side * (in + rail.out() / 2), z), rail.hole())).toList();
        return new Plate(List.of(new Spot(side * in, 0), new Spot(side * (in + rail.out()), 0),
                new Spot(side * (in + rail.out()), end), new Spot(side * in, end)), holes,
                new Vec3(0, rail.thick() / 2 - figures.casting().sides().foot(), 0), new Vec3(1, 0, 0), ALONG,
                rail.thick()).mesh();
    }

    private List<Spot> pad() {
        final Casting.Pad pad = figures.casting().pad();
        return around(pad.half(), pad.high());
    }

    private List<List<Spot>> holes() {
        final Casting.Pad pad = figures.casting().pad();
        final List<List<Spot>> all = new ArrayList<>(List.of(around(pad.window().u(), pad.window().v())));
        around(pad.half() - pad.in(), pad.high() - pad.in())
                .forEach(at -> all.add(new Outlines(12).circle(at, pad.hole())));
        return all;
    }

    private List<Spot> around(final double half, final double high) {
        return List.of(new Spot(-half, -high), new Spot(half, -high), new Spot(half, high), new Spot(-half, high));
    }
}
