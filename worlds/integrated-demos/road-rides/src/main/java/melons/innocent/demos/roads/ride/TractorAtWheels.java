package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import melons.innocent.extended.controls.HandWheel;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.frame.truck.axles.TruckSteered;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.parts.moving.Turns;

/**
 * What a road tractor's parts do as its wheels turn: its front wheels about their king pins, its steering's rods and
 * arms going with them as they are made; every wheel round, with its hub and its brake's disc, as far as the truck has
 * rolled; and its steering wheel. Its axles stay on the road, and its frame goes on its springs over them. Its springs
 * go with the frame, and the shafts to its axles stand still: neither is seen from the road.
 */
final class TractorAtWheels implements AtWheels {

    private static final String WHEEL = "wheel";

    private final TruckSteered steered;
    private final List<Spinning> spinning;
    private final Set<String> down = new HashSet<>();
    private final double round;
    private final HandWheel wheel;

    /** Those of the truck {@code riding} so, steered by {@code wheel}. */
    TractorAtWheels(final TruckRiding riding, final HandWheel wheel) {
        this.steered = riding.steered();
        this.spinning = riding.turning("").stream().filter(s -> s.shaft().endsWith(WHEEL)).toList();
        this.round = 2 * Math.PI * riding.middles().getFirst().y();
        this.wheel = wheel;
        // what an axle moves as it was made is fast to it; what is made afresh reaches from it to the frame
        riding.posed(riding.axles().stream().map(axle -> new Lifted(0, 0)).toList()).parts().forEach((name, at) -> {
            if (at.form().isEmpty()) {
                down.add(name);
            }
        });
    }

    @Override
    public boolean stays(final PartAt part) {
        return down.contains(part.said());
    }

    @Override
    public Function<PartAt, Mat4> moved(final double steer, final double rolled) {
        final Map<String, Double> made = new HashMap<>();
        spinning.forEach(s -> made.put(s.shaft(), rolled / round));
        final Posture axle = steered.at(steer);
        final Map<String, Mat4> moved = new HashMap<>();
        axle.with(axle.spun(spinning, new Turns(made))).parts().forEach((name, at) -> moved.put(name, at.moved()
                .placing()));
        final Mat4 still = new Mat4();
        final Mat4 hand = wheel.turned(steer);
        return part -> wheel.turns(part.part()) ? hand : moved.getOrDefault(part.said(), still);
    }
}
