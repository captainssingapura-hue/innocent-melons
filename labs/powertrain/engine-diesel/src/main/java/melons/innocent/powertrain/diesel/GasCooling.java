package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.AirAndFuel;
import melons.innocent.powertrain.parts.BandJoint;
import melons.innocent.powertrain.parts.GasPiping;
import melons.innocent.powertrain.parts.ThermostatHousing;

import java.util.ArrayList;
import java.util.List;

/**
 * What cools some of a diesel's burnt gas and puts it in with its air again, on the rest of the engine: on its head's
 * right, over the exhaust manifold, what gathers its water, and on the front of that what its thermostat is in;
 * strapped to that its cooler, the gas brought up to it from the manifold's front half; and the pipes that take that
 * across the engine's front and back along its left into the inlet manifold. Made once and its parts kept.
 */
public final class GasCooling {

    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 LEFT = new Vec3(-1, 0, 0);
    private final CoolingFigures figures;
    private final DieselFigures engine;
    private final Part head;
    private final List<Connection> joined = new ArrayList<>();

    /** It, made to {@code figures}, on {@code head}, its gas from {@code manifold} and on to {@code inlet}. */
    GasCooling(final CoolingFigures figures, final DieselFigures engine, final Part head, final Part manifold,
               final Part inlet) {
        this.figures = figures;
        this.engine = engine;
        this.head = head;
        final Part cooler = carried();
        final Part up = figures.valve().part(called("exhaust gas valve and pipe"), manifold.point("cooler").at(),
                cooler.point("in").at(), HeadPlan.ALONG, figures.behind());
        join(manifold, "cooler", up, "from", Joining.BOLTED);
        final BandJoint joint = figures.cooler().joint();
        for (final String end : List.of("from", "to")) {
            join(up, end, joint.part(called("exhaust gas pipe's " + (end.equals("to") ? "upper" : "lower") + " band"),
                    up.point(end).at(), HeadPlan.ALONG, RIGHT), "joint", Joining.BOLTED);
        }
        over(cooler, inlet);
    }

    /** How its parts are joined, to each other and to the rest of the engine. */
    public List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** Whether {@code part} is one of its parts. */
    public boolean has(final Part part) {
        return joined.stream().anyMatch(on -> on.carried() == part);
    }

    /** The cooler, on what gathers the water, in its straps, the water's tubes between the two. */
    private Part carried() {
        final List<Vec3> feet = new ArrayList<>();
        for (int k = 0; k < engine.cylinders().count(); k++) {
            feet.add(head.point("water " + (k + 1)).at());
        }
        final Vec3 at = new Vec3(figures.at().x(), engine.face() + figures.at().y(), figures.at().z());
        final Part gallery = figures.gallery().part(called("water manifold"), feet, RIGHT, figures.ends(),
                figures.straps(), at.y() - feet.getFirst().y(), figures.water());
        join(head, "water 1", gallery, "foot 1", Joining.BOLTED);
        final Part housing = figures.housing().part(called("thermostat housing"), gallery.point("front").at(),
                figures.gallery().outside());
        join(gallery, "front", housing, ThermostatHousing.ON, Joining.BOLTED);
        final Part cooler = figures.cooler().part(called("exhaust gas cooler"), at, HeadPlan.ALONG, LEFT,
                figures.water().stream().map(z -> z - at.z()).toList());
        for (int k = 1; k <= figures.straps().size(); k++) {
            final Vec3 foot = gallery.point("block " + k).at();
            join(gallery, "block " + k, figures.strap().part(called("cooler strap " + k), new Vec3(at.x(), at.y(),
                    foot.z()), LEFT, at.x() - foot.x()), "foot", Joining.BOLTED);
        }
        for (int k = 1; k <= figures.water().size(); k++) {
            final Part tube = watered(k, gallery.point("water " + k).at(), cooler.point("water " + k).at());
            join(gallery, "water " + k, tube, "from", Joining.SEATED);
            if (k == 1) {
                join(tube, "to", cooler, "water 1", Joining.SEATED);
            }
        }
        return cooler;
    }

    private Part watered(final int which, final Vec3 from, final Vec3 to) {
        final Spot tube = figures.tube();
        final Mesh form = new Sleeve(from.plus(to).times(0.5), RIGHT, to.minus(from).length(), tube.u(),
                tube.u() - tube.v(), 24).mesh();
        return new Part(called("cooler water tube " + which), Group.ENGINE, false, List.of(new Point("from", from),
                new Point("to", to)), form, figures.cooler().made()).as(new AirAndFuel.ConnectingTube());
    }

    /** What takes the gas over from {@code cooler} to {@code inlet}. */
    private void over(final Part cooler, final Part inlet) {
        final GasPiping piping = figures.piping();
        final CoolingFigures.Route route = figures.route();
        final Vec3 out = cooler.point("out").at();
        final Vec3 begun = out.plus(LEFT.times(route.gap()));
        join(cooler, "out", piping.tube(called("exhaust gas tube"), out, LEFT), "on", Joining.SEATED);
        final Part across = piping.crossover(called("exhaust gas crossover"), begun, new Vec3(-route.first(), out.y(),
                out.z()), head.point("front").at(), HeadPlan.ALONG);
        join(head, "front", across, "head", Joining.BOLTED);
        final Part venturi = piping.venturi(called("exhaust gas venturi"), across.point("to").at(),
                new Vec3(-route.next(), out.y(), out.z()));
        join(across, "to", venturi, "from", Joining.BOLTED);
        final Vec3 end = venturi.point("to").at();
        final Part hose = piping.hose(called("exhaust gas hose"), end, LEFT);
        join(venturi, "to", hose, "on", Joining.SEATED);
        for (int k = 1; k <= 2; k++) {
            join(hose, "clamp " + k, piping.clamp(called("exhaust gas hose's clamp " + k),
                    hose.point("clamp " + k).at(), LEFT), "on", Joining.SEATED);
        }
        final Vec3 in = inlet.point("gas").at();
        join(inlet, "gas", piping.mixer(called("exhaust gas mixer pipe"), List.of(end.plus(LEFT.times(route.gap())),
                new Vec3(in.x(), end.y(), end.z()), new Vec3(in.x(), end.y(), in.z()), in)), "to", Joining.BOLTED);
    }

    private String called(final String what) {
        return engine.name() + " " + what;
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
