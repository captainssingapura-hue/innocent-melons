package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;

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
 * Moved by propellers, and by what the air does to its wings and its tail. Nothing here keeps it level or in the air:
 * that is for whoever has its controls.
 */
final class OnWings implements Mover {

    /** How quickly a propeller comes to its speed, a second, with power, and how quickly it runs down with none. */
    private static final double COMES = 1.5;
    private static final double RUNS_DOWN = 0.25;
    private static final double STOPS = 1;
    /** With less than this, in watts, a propeller is not kept at its speed. */
    private static final double SOME = 1_000;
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

    /** As {@code before} has it, so {@code high} over what is under it, its controls to come where {@code wanted}. */
    OnWings(final Flight before, final MovedBy.Winged by, final Controls wanted, final double high) {
        this.craft = before.craft();
        this.by = by;
        this.wanted = wanted;
        this.high = high;
        this.thick = before.air().thick();
        this.controls = before.controls();
        this.spins = before.spins();
        this.wide = 2 * by.wings().strips().stream().mapToDouble(strip -> strip.at().across()).max().orElse(1);
    }

    /** How much of what its wings push down they still can: less, near the ground. */
    private double near() {
        final double over = (high + craft.middle().up() + by.wings().strips().getFirst().at().up()) / wide;
        return FEELS * over * over / (1 + FEELS * over * over);
    }

    @Override
    public double pushed(final Body body, final Supply supply, final boolean stands, final double seconds) {
        controls = controls.toward(wanted, seconds);
        final Turn back = body.moves().turned().back();
        final Spot goes = back.turned(body.goes());
        final Spot turns = back.turned(body.spins());
        final double gives = Math.min(supply.most(), controls.power() * craft.watts());
        final List<Double> washes = new ArrayList<>();
        final List<Spin> next = new ArrayList<>();
        for (int k = 0; k < spins.size(); k++) {
            final Feathered propeller = by.propellers().get(k);
            final Spin spin = spun(propeller, spins.get(k), supply, seconds);
            washes.add(pulled(body, propeller, spin, gives / spins.size(), goes.plus(turns.cross(propeller.fan()
                    .at())), next));
        }
        spins = next;
        final Wings.Does does = by.wings().does(new Flow(goes, turns, thick, washes, near()), controls.levers());
        body.pushed(body.way(does.pushed()));
        body.wrung(body.way(does.turned()));
        return gives;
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

    private Spin spun(final Feathered propeller, final Spin spin, final Supply supply, final double seconds) {
        final double to = supply.steady() > SOME ? propeller.turns() : 0;
        final double comes = spin.turns() + (to - spin.turns()) * (to > 0 ? COMES : RUNS_DOWN) * seconds;
        final double turns = to > 0 || comes > STOPS ? comes : 0;
        return new Spin(turns, spin.round() + propeller.fan().way() * turns * seconds, spin.lifts());
    }

    @Override
    public List<Spin> spins() {
        return List.copyOf(spins);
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
