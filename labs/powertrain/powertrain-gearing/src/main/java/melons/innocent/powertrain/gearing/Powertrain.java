package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * An engine with a gearbox behind it, as one: all that drives, as far as the gearbox's last shaft. It drives any
 * {@link Load}, and knows none; whatever is to be driven takes any of these and need not be changed for it. When the
 * gearbox changes is set for the engine it is behind.
 *
 * @param motor the engine
 * @param brake its own brake, where it has one
 * @param box   the gearbox, which must be able to take what the engine gives
 */
public record Powertrain(Motor motor, Optional<Retarder> brake, Gearboxes box) {

    public Powertrain {
        if (!box.fits(motor)) {
            throw new IllegalArgumentException("a " + box.title() + " cannot take " + motor.name());
        }
    }

    /** The same engine with {@code other} behind it. */
    public Powertrain with(final Gearboxes other) {
        return new Powertrain(motor, brake, other);
    }

    /** The gearboxes that can take all its engine gives, the one it has and of each other kind the lightest. */
    public List<Gearboxes> fitting() {
        final List<Gearboxes> all = Arrays.stream(Gearboxes.values()).filter(b -> b.fits(motor)).toList();
        return all.stream().filter(b -> b == box || !b.title().equals(box.title())
                && all.stream().filter(o -> o.title().equals(b.title())).findFirst().orElseThrow() == b).toList();
    }

    /** It, turning {@code load} ahead. */
    public HaulStand ahead(final Load load) {
        return new HaulStand(motor, brake, box.gears(), box.shifting(motor), load);
    }

    /** It, turning {@code load} back: with nothing but its gear for that, and {@code load} said the way that goes. */
    public HaulStand back(final Load load) {
        return new HaulStand(motor, brake, box.gears().with(new Ladder(box.back())), box.shifting(motor), load);
    }

    /** Its engine by itself, out of gear, {@code seconds} on from {@code was} and doing as {@code asked}. */
    public Stood alone(final Stood was, final HaulAsked asked, final double seconds) {
        return new EngineStand(motor, brake).stepped(was, new StandAsked(asked.on(), asked.throttle(), asked.braking(),
                new StandLoad()), seconds);
    }
}
