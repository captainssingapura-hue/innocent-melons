package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What takes a diesel's fuel from its pump to its injectors, as hard pressed as that is: a rail that holds some of it
 * ready, thick walled pipes with a nut on either end, and for each injector a rod with a hole through it, in through
 * the head's side.
 *
 * @param rail how far round the rail is outside, and inside
 * @param stub what a pipe is screwed on to: how far round, and how long
 * @param pipe how far round a pipe is outside, and inside
 * @param bent how round it is bent
 * @param nut  a pipe's nut: how far round, and how long
 * @param rod  a rod: how far round outside, and inside
 * @param held the nut that holds one in the head: how far round, and how long
 * @param post what the rail stands on: how far round
 * @param round how many flat sides they are round in
 * @param made what they are made of
 */
public record FuelPiping(Spot rail, Spot stub, Spot pipe, double bent, Spot nut, Spot rod, Spot held, double post,
                         int round, Made made) {

    /** Where a pipe is screwed on to the rail: how far along that from its first end, and which way from it. */
    public record Tap(String called, double along, Vec3 way) {
    }

    /**
     * The rail, from {@code from} to {@code to}, closed there; a stub at each of {@code taps}, and down from it a post
     * to each of {@code feet}. Its points: each stub's end, called as its tap is, and each foot.
     */
    public Part rail(final String name, final Vec3 from, final Vec3 to, final List<Tap> taps, final List<Vec3> feet) {
        final Shapes shapes = new Shapes(round);
        final Vec3 way = to.minus(from).unit();
        final List<Mesh> forms = new ArrayList<>(List.of(new Sleeve(from.plus(to).times(0.5), way,
                to.minus(from).length(), rail.u(), rail.v(), round).mesh(),
                shapes.drum(from.minus(way.times(stub.u())), from, rail.u()),
                shapes.drum(to, to.plus(way.times(stub.u())), rail.u())));
        final List<Point> points = new ArrayList<>();
        for (final Tap tap : taps) {
            final Vec3 on = from.plus(way.times(tap.along()));
            final Vec3 end = on.plus(tap.way().times(rail.u() + stub.v()));
            forms.add(new Sleeve(on.plus(tap.way().times(rail.u() + (stub.v() - 0.2) / 2)), tap.way(),
                    stub.v() + 0.2, stub.u(), pipe.v(), round).mesh());
            points.add(new Point(tap.called(), end));
        }
        for (final Vec3 foot : feet) {
            forms.add(shapes.drum(foot, new Vec3(foot.x(), from.y() - rail.u() + 0.2, foot.z()), post));
            points.add(new Point("foot " + (feet.indexOf(foot) + 1), foot));
        }
        return part(name, points, forms, new AirAndFuel.FuelRail());
    }

    /** A pipe through {@code corners}, a nut round either end. Its points: its two ends. */
    public Part pipe(final String name, final List<Vec3> corners) {
        final Vec3 first = corners.getFirst();
        final Vec3 last = corners.getLast();
        final Vec3 out = corners.get(1).minus(first).unit();
        final Vec3 in = last.minus(corners.get(corners.size() - 2)).unit();
        return part(name, List.of(new Point("from", first), new Point("to", last)), List.of(
                new BentPipe(new Bends(corners, bent).course(), pipe.u(), pipe.u() - pipe.v(), round).mesh(),
                new Sleeve(first.plus(out.times(nut.v() / 2)), out, nut.v(), nut.u(), pipe.u(), round).mesh(),
                new Sleeve(last.minus(in.times(nut.v() / 2)), in, nut.v(), nut.u(), pipe.u(), round).mesh()),
                new AirAndFuel.FuelPipe());
    }

    /**
     * A rod from {@code from}, where its pipe is, to {@code to}, at its injector; its nut on the head at {@code on}.
     */
    public Part rod(final String name, final Vec3 from, final Vec3 to, final Vec3 on) {
        final Vec3 way = to.minus(from).unit();
        return part(name, List.of(new Point("from", from), new Point("to", to), new Point("head", on)), List.of(
                new Sleeve(from.plus(to).times(0.5), way, to.minus(from).length(), rod.u(), rod.v(), round).mesh(),
                new Sleeve(on.minus(way.times(held.v() / 2)), way, held.v(), held.u(), rod.u(), round).mesh()),
                new AirAndFuel.FuelConnector());
    }

    private Part part(final String name, final List<Point> points, final List<Mesh> forms,
                      final Leaf<?> kind) {
        return new Part(name, Group.ENGINE, false, points, new Shapes(round).joined(forms), made).as(kind);
    }
}
