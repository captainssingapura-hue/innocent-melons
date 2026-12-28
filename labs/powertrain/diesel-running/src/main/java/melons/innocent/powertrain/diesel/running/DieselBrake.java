package melons.innocent.powertrain.diesel.running;

import melons.innocent.powertrain.diesel.DieselBuild;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Retarder;

import java.util.ArrayList;
import java.util.List;

/**
 * How hard a truck's diesel's own brake holds it back, worked out from its valves, its lobes and its cylinders ({@link
 * CylinderGas}): over what it takes to turn the engine anyway. That it goes on from 900 turns a minute is Claude's
 * estimate.
 *
 * @param build all the engine is made to
 * @param limit how fast it may turn
 */
record DieselBrake(DieselBuild build, double limit) {

    private static final double FROM = 900;
    private static final double EVERY = 100;

    /** It, on in every cylinder. */
    Retarder retarder() {
        final CylinderGas gas = new CylinderGas(build.bottom(), build.top());
        final List<Pulling.At> holds = new ArrayList<>();
        for (double revs = FROM; revs <= limit; revs += EVERY) {
            holds.add(new Pulling.At(revs, build.bottom().cylinders().count() * gas.holds(revs)));
        }
        return new Retarder(new Pulling(holds), FROM);
    }
}
