package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.powertrain.running.Stood;

import java.util.Optional;

/**
 * An engine on the test stand with a gearbox bolted to it, and behind that, in place of a water brake, a load that
 * can be got going, as a vehicle is. Stepped a moment at a time, as {@link EngineStand} is; an engine goes from the one
 * to the other as it is ({@link Hauled#Hauled(Stood)}).
 *
 * @param motor    the engine
 * @param brake    its own brake, where it has one
 * @param gears    the gearbox
 * @param shifting when that changes
 * @param load     what it turns
 */
public record HaulStand(Motor motor, Optional<Retarder> brake, Gears gears, Shifting shifting, Load load) {

    /** How long a step is cut into for its sums, at most, in seconds. */
    private static final double FINE = 1.0 / 960;

    /** {@code seconds} on from {@code was}, doing as {@code asked}. */
    public Hauled stepped(final Hauled was, final HaulAsked asked, final double seconds) {
        final int gear = new Choosing(this).gear(was, asked);
        final int times = Math.max(1, (int) Math.ceil(seconds / FINE - 1e-9));
        return switch (gears) {
            case final Gears.OneClutch one -> {
                final LettingGo changing = new LettingGo(this, one, was, gear);
                for (int k = 0; k < times; k++) {
                    changing.on(asked, seconds / times);
                }
                yield changing.now();
            }
            case final Gears.TwoClutches two -> crossed(new HandingOver.ByClutch(two.clutch()), two.crosses(), was,
                    gear, asked, seconds, times);
            case final Gears.Automatic oil -> crossed(new HandingOver.ByOil(oil.converter()), oil.crosses(), was, gear,
                    asked, seconds, times);
        };
    }

    private Hauled crossed(final HandingOver.Joint joint, final double crosses, final Hauled was, final int gear,
                           final HaulAsked asked, final double seconds, final int times) {
        final HandingOver changing = new HandingOver(this, joint, crosses, was, gear);
        for (int k = 0; k < times; k++) {
            changing.on(asked, seconds / times);
        }
        return changing.now();
    }
}
