package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import melons.innocent.core.air.Blades;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.wing.Airscrew;
import melons.innocent.core.wing.Flow;
import melons.innocent.core.wing.Wings;

/**
 * Moved by propellers or jets, and by what the air does to its wings and its tail. Nothing here keeps it level or in
 * the air:
 * that is for whoever has its controls.
 */
final class OnWings implements Mover {

    /** How quickly a propeller comes to its speed, a second, with power, and how quickly it runs down with none. */
    private static final double COMES = 1.5;
    /** How hard its jets are to work to hold it back, all of that turned ahead, and how much of their pull does. */
    private static final double HARD = 0.75;
    private static final double AHEAD = 0.35;
    private static final double RUNS_DOWN = 0.25;
    private static final double STOPS = 1;
    /** How many times as high as it is wide a wing still feels the ground, squared. */
    private static final double FEELS = 256;

    private final Craft craft;
    private final MovedBy.Winged by;
    private final Controls wanted;
    private final double high;
    private final double wide;
    private final double thick;
    private Controls controls;
    private List<Spin> spins;
    private final Optional<Blowing> blown;

    /** As {@code before} has it, so {@code high} over what is under it, its controls to come where {@code wanted}. */
    OnWings(final Flight before, final MovedBy.Winged by, final Controls wanted, final double high) {
        this.craft = before.craft();
        this.by = by;
        this.wanted = wanted;
        this.high = high;
        this.thick = before.air().thick();
        this.controls = before.controls();
        this.spins = before.spins().subList(0, by.propellers().size());
        this.blown = by.blown().map(one -> new Blowing(one, before));
        this.wide = 2 * by.wings().strips().stream().mapToDouble(strip -> strip.at().across()).max().orElse(1);
    }

    /** How much of what its wings push down they still can: less, near the ground. */
    private double near() {
        final double over = (high + craft.middle().up() + by.wings().strips().getFirst().at().up()) / wide;
        return FEELS * over * over / (1 + FEELS * over * over);
    }

    @Override
    public double pushed(final Body body, final Supply supply, final boolean stands, final double seconds) {
        controls = controls.toward(wanted, seconds, by.jets().isPresent());
        final Turn back = body.moves().turned().back();
        final Spot goes = back.turned(body.goes());
        final Spot turns = back.turned(body.spins());
        // where each has an engine of its own, what has failed turns nothing, and the others no harder for that
        final List<Integer> turned = IntStream.range(0, spins.size()).filter(k -> supply.runs(own(supply) ? k :
                0)).boxed() .toList();
        final double readies = blown.map(one -> one.pushed(body, controls, supply.most(), seconds)).orElse(0.0);
        final double each = turned.isEmpty() ? 0 : Math.max(0, Math.min(supply.most() / turned.size(), controls.power()
                * craft.watts() / spins.size()) - readies);
        final List<Double> washes = new ArrayList<>();
        final List<Spin> next = new ArrayList<>();
        for (int k = 0; k < spins.size() && supply instanceof Jets jets; k++) {
            streamed(body, by.propellers().get(k), spins.get(k), jets, seconds, next);
        }
        for (int k = 0; k < spins.size() && !(supply instanceof Jets); k++) {
            final Feathered propeller = by.propellers().get(k);
            final Spin spin = spun(propeller, spins.get(k), turned.contains(k), seconds);
            washes.add(pulled(body, propeller, spin, turned.contains(k) ? each : 0,
                    goes.plus(turns.cross(propeller.fan() .at())), next));
        }
        spins = next;
        final Wings.Does does = by.wings().does(new Flow(goes, turns, thick, washes, near()), controls.levers());
        body.pushed(body.way(does.pushed()));
        body.wrung(body.way(does.turned()));
        return supply instanceof Jets ? asked() * craft.watts() : each * turned.size() + readies;
    }

    /** What a jet is told: how far its lever is, and it sees itself to what it can do for that; or, less than nought,
     * how hard it is to push back. */
    private double asked() {
        final double back = HARD * Math.max(0, 2 * controls.pushes() - 1);
        return back > controls.power() ? -back : controls.power();
    }

    /** {@code body} pulled by the {@code next}th of its {@code jets}, that behind {@code fan}. */
    private void streamed(final Body body, final Feathered fan, final Spin was, final Jets jets, final double seconds,
                          final List<Spin> next) {
        // what is turned ahead holds it back, though less hard than it would pull
        final double pulls = jets.pulls(next.size()) * (1 - (jets.by().backs(next.size()) ? 1
                + AHEAD : 0) * controls.pushes());
        final double turns = jets.turns(next.size()) * fan.turns();
        body.pushed(body.way(fan.fan().faces().times(pulls)), body.out(fan.fan().at()));
        next.add(new Spin(turns, was.round() + fan.fan().way() * turns * seconds, pulls));
    }

    /** Whether each propeller has an engine to itself. */
    private boolean own(final Supply supply) {
        return supply instanceof Turbines turbines && turbines.by().many() == spins.size();
    }

    /** {@code body} pulled by one propeller on {@code watts}, which is added to {@code next}; how hard it blows. */
    private double pulled(final Body body, final Feathered propeller, final Spin spin, final double watts,
                          final Spot goes, final List<Spin> next) {
        final Fan fan = propeller.fan();
        final Airscrew.Does does = new Airscrew(new Blades(fan.reach(), fan.blade(), 0), fan.faces(), Math.max(1, spin
                .turns())).does(watts, goes, thick);
        body.pushed(body.way(fan.faces().times(does.pulls())), body.out(fan.at()));
        // what turns it turns the aircraft the other way
        body.wrung(body.way(fan.faces().times(-fan.way() * watts / Math.max(1, spin.turns()))));
        next.add(new Spin(spin.turns(), spin.round(), does.pulls()));
        return does.blows();
    }

    private Spin spun(final Feathered propeller, final Spin spin, final boolean turned, final double seconds) {
        final double to = turned ? propeller.turns() : 0;
        final double comes = spin.turns() + (to - spin.turns()) * (to > 0 ? COMES : RUNS_DOWN) * seconds;
        final double turns = to > 0 || comes > STOPS ? comes : 0;
        return new Spin(turns, spin.round() + propeller.fan().way() * turns * seconds, spin.lifts());
    }

    @Override
    public List<Spin> spins() {
        return Stream.concat(spins.stream(), blown.map(Blowing::spin).stream()).toList();
    }

    /** Nothing: whoever flies it does that. */
    @Override
    public Kept kept() {
        return new Kept();
    }

    @Override
    public Controls controls() {
        return controls;
    }
}
