package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.parts.FuelPiping;
import melons.innocent.powertrain.parts.Turbocharger;

import java.util.ArrayList;
import java.util.List;

/**
 * What a diesel breathes and burns through, put on the rest of it: on its head's right its exhaust manifold in three
 * pieces, and under the middle one its turbocharger; on its left its inlet manifold, its fuel's rail on that; over each
 * cylinder its injector, a rod in to that through the head's side and a pipe to the rod from the rail; and from its
 * fuel pump two more to the rail. Made once and its parts kept.
 */
public final class Breathing {

    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 LEFT = new Vec3(-1, 0, 0);
    private final BreathingFigures figures;
    private final HeadPlan plan;
    private final Part head;
    private final Turbocharger.Built turbo;
    private final Part inlet;
    private final Part manifold;
    private final List<Connection> joined = new ArrayList<>();

    /** It, made to {@code figures}, on {@code top}'s head, its fuel from {@code pump}. */
    Breathing(final BreathingFigures figures, final HeadPlan plan, final TopEnd top, final Part pump) {
        this.figures = figures;
        this.plan = plan;
        this.head = top.head();
        this.manifold = middle();
        this.turbo = exhaust();
        this.inlet = figures.inlet().part(called("inlet manifold"), ports(true, 0, count()), LEFT,
                figures.rail().feet());
        join(head, "inlet port 1", inlet, "port 1", Joining.BOLTED);
        final Part rail = rail(inlet);
        join(inlet, "top 1", rail, "foot 1", Joining.BOLTED);
        for (int k = 0; k < count(); k++) {
            injected(k, rail);
        }
        fed(pump, rail);
    }

    /** How its parts are joined, to each other and to the rest of the engine. */
    public List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** The middle piece of its exhaust manifold. */
    Part manifold() {
        return manifold;
    }

    /** Its inlet manifold. */
    Part inlet() {
        return inlet;
    }

    /** Whether {@code part} is one of its parts. */
    public boolean has(final Part part) {
        return joined.stream().anyMatch(on -> on.carried() == part);
    }

    /** Whether {@code part} is one of its turbocharger's. */
    public boolean turbocharger(final Part part) {
        return turbo.parts().stream().anyMatch(p -> p == part);
    }

    private Part middle() {
        final int half = count() / 2;
        return figures.exhaust().middle(called("exhaust manifold, middle"), ports(false, half - 1, half + 1), RIGHT,
                plan.figures().main(half - 1), plan.figures().main(half + 1));
    }

    /** Its exhaust manifold, each half its cylinders to one side of the turbocharger, and that on it. */
    private Turbocharger.Built exhaust() {
        final int half = count() / 2;
        final double front = plan.figures().main(half - 1);
        final double rear = plan.figures().main(half + 1);
        join(head, "exhaust port " + half, manifold, "port 1", Joining.BOLTED);
        join(head, "exhaust port " + (half - 1), figures.exhaust().end(called("exhaust manifold, front"),
                ports(false, 0, half - 1).reversed(), RIGHT, front), "port 1", Joining.BOLTED);
        join(head, "exhaust port " + (half + 2), figures.exhaust().end(called("exhaust manifold, rear"),
                ports(false, half + 1, count()), RIGHT, rear), "port 1", Joining.BOLTED);
        final Turbocharger.Built built = figures.turbo().placed(called("turbocharger's"),
                manifold.point("turbocharger").at(), HeadPlan.UP.times(-1), RIGHT, HeadPlan.ALONG, HeadPlan.UP);
        join(manifold, "turbocharger", built.casing(), "manifold", Joining.BOLTED);
        joined.addAll(built.joined());
        return built;
    }

    private Part rail(final Part inlet) {
        final BreathingFigures.Rail at = figures.rail();
        final List<FuelPiping.Tap> taps = new ArrayList<>();
        for (int k = 0; k < count(); k++) {
            taps.add(new FuelPiping.Tap("injector " + (k + 1), plan.figures().along(k) + at.side() - at.from(),
                    HeadPlan.UP));
        }
        taps.add(new FuelPiping.Tap("pump 1", at.feed() / 2, LEFT));
        taps.add(new FuelPiping.Tap("pump 2", at.feed(), LEFT));
        final List<Vec3> feet = new ArrayList<>();
        for (int k = 0; k < at.feet().size(); k++) {
            feet.add(inlet.point("top " + (k + 1)).at());
        }
        return figures.piping().rail(called("fuel rail"), plan.at(true, at.at(), at.from()),
                plan.at(true, at.at(), at.to()), taps, feet);
    }

    /** What sprays cylinder {@code k}'s fuel, and what brings that from {@code rail}. */
    private void injected(final int k, final Part rail) {
        final BreathingFigures.Rail at = figures.rail();
        final String which = " " + (k + 1);
        final Part injector = figures.injector().part(called("injector" + which), head.point("injector" + which).at()
                .minus(HeadPlan.UP.times(figures.below())), HeadPlan.UP, LEFT);
        final Vec3 on = head.point("fuel" + which).at();
        final Part rod = figures.piping().rod(called("fuel connector" + which), new Vec3(-at.rod(), on.y(), on.z()),
                injector.point("fuel").at(), on);
        final Vec3 stub = rail.point("injector" + which).at();
        final Vec3 out = new Vec3(-at.clear().u(), on.y(), on.z());
        final double high = plan.figures().face() + at.clear().v();
        final Part pipe = figures.piping().pipe(called("fuel pipe" + which), List.of(rod.point("from").at(), out,
                new Vec3(out.x(), high, out.z()), new Vec3(stub.x(), high, stub.z()), stub));
        join(head, "fuel" + which, rod, "head", Joining.BOLTED);
        join(rod, "to", injector, "fuel", Joining.SEATED);
        join(rod, "from", pipe, "from", Joining.BOLTED);
    }

    /** The pump's two pipes, each up from one of its heads and over to the rail's side. */
    private void fed(final Part pump, final Part rail) {
        for (int k = 1; k <= 2; k++) {
            final Vec3 from = pump.point("fuel " + k).at();
            final Vec3 up = from.minus(pump.point("foot").at());
            final Vec3 way = new Vec3(up.x(), up.y(), 0).unit();
            final Vec3 to = rail.point("pump " + k).at();
            final Vec3 over = from.plus(way.times((to.y() - from.y()) / way.y()));
            final Part pipe = figures.piping().pipe(called("fuel feed pipe " + k), List.of(from, over,
                    new Vec3(to.x() - (to.x() - over.x()) / 2, to.y(), to.z()), to));
            join(pump, "fuel " + k, pipe, "from", Joining.BOLTED);
        }
    }

    /** Where the ports of cylinders {@code from} up to {@code to} are at the head's side. */
    private List<Vec3> ports(final boolean in, final int from, final int to) {
        final List<Vec3> all = new ArrayList<>();
        for (int k = from; k < to; k++) {
            all.add(head.point((in ? "inlet" : "exhaust") + " port " + (k + 1)).at());
        }
        return all;
    }

    private int count() {
        return plan.figures().cylinders().count();
    }

    private String called(final String what) {
        return plan.figures().name() + " " + what;
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
