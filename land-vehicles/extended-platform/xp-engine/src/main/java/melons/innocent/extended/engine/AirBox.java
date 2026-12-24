package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * An engine in line's inlet manifold: one long box beside its head that every cylinder's ports are fed from, growing
 * from its closed end to its mouth at the other as more goes through it.
 *
 * @param runner what goes from it to each cylinder
 * @param places what it is at each place along the engine, its closed end first and its mouth last
 * @param wall   how thick its wall is
 * @param lip    what stands out round its mouth: how far, and how wide
 * @param round  how many points round it is drawn in
 * @param made   what it is made of
 */
public record AirBox(PortRunner runner, List<Place> places, double wall, Spot lip, int round, Made made) {

    public AirBox {
        places = List.copyOf(places);
    }

    /**
     * One place along it.
     *
     * @param along  where along the engine
     * @param off    how far its middle is from the head, and how far over the ports' middles
     * @param inside how wide it is inside, away from the head, and how high
     */
    public record Place(double along, Spot off, Section inside) {
    }

    /**
     * It, on the head's ports {@code ports}, one for each cylinder, {@code way} from them. Its points: each port; its
     * mouth; and each of {@code tops}, on its top so far along the engine.
     */
    public Part part(final String name, final List<Vec3> ports, final Vec3 way, final List<Double> tops) {
        final Vec3 up = new Vec3(0, 1, 0);
        final Vec3 base = new Vec3(ports.getFirst().x(), ports.getFirst().y(), 0);
        final List<Mesh> made = new ArrayList<>();
        final List<Point> points = new ArrayList<>();
        for (final Vec3 port : ports) {
            final Place here = at(port.z());
            made.addAll(runner.meshes(port, way, here.off().u() - here.inside().wide() / 2 - wall / 2));
            points.add(new Point("port " + (points.size() + 1), port));
        }
        made.add(new Duct(places.stream().map(p -> new Duct.Station(middle(base, way, p), new Vec3(1, 0, 0), up,
                p.inside(), wall)).toList(), round).mesh());
        final Place closed = places.getFirst();
        final double on = Math.signum(places.getLast().along() - closed.along());
        made.add(new Plate(outline(closed.inside()), List.of(), middle(base, way, closed).minus(new Vec3(0, 0,
                on * wall / 2)), new Vec3(1, 0, 0), up, wall).mesh());
        final Place mouth = places.getLast();
        final double outer = mouth.inside().wide() / 2 + wall;
        made.add(new Sleeve(middle(base, way, mouth).minus(new Vec3(0, 0, on * lip.v() / 2)), new Vec3(0, 0, 1),
                lip.v(), outer + lip.u(), outer, round).mesh());
        points.add(new Point("in", middle(base, way, mouth)));
        for (int k = 0; k < tops.size(); k++) {
            final Place under = at(tops.get(k));
            points.add(new Point("top " + (k + 1), middle(base, way, under).plus(up.times(under.inside().high() / 2
                    + wall))));
        }
        return new Part(name, Group.ENGINE, false, points, new Shapes(round).joined(made), this.made)
                .as(new EngineParts.InletManifoldForInline());
    }

    private Vec3 middle(final Vec3 base, final Vec3 way, final Place place) {
        return base.plus(way.times(place.off().u())).plus(new Vec3(0, place.off().v(), place.along()));
    }

    /** What it is {@code along} the engine, evenly between the places either side. */
    private Place at(final double along) {
        for (int i = 0; i + 1 < places.size(); i++) {
            final Place a = places.get(i);
            final Place b = places.get(i + 1);
            final double share = (along - a.along()) / (b.along() - a.along());
            if (share >= 0 && share <= 1) {
                return new Place(along, new Spot(a.off().u() + (b.off().u() - a.off().u()) * share,
                        a.off().v() + (b.off().v() - a.off().v()) * share), a.inside().toward(b.inside(), share));
            }
        }
        throw new IllegalArgumentException("nothing of it at " + along);
    }

    private List<Spot> outline(final Section inside) {
        final Section outer = new Section(inside.wide() + 2 * wall, inside.high() + 2 * wall, inside.round());
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i < round; i++) {
            final double[] on = outer.at(2 * Math.PI * i / round);
            all.add(new Spot(on[0], on[1]));
        }
        return all;
    }
}
