package melons.innocent.extended.running;

import melons.innocent.powertrain.running.Motor;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalDouble;

/**
 * A vehicle as the test stand puts it behind an engine and a gearbox: as much to move as it is, empty and laden.
 *
 * @param motor    the engine it has
 * @param shifting when its gearbox changes
 * @param own      the gearbox it comes with
 * @param empty    what the gearbox turns, but for its axles' own gear, empty
 * @param laden    the same, laden
 * @param axles    its axles' own gear; none, where it takes whatever goes with the gearbox
 */
public record Hauler(Motor motor, Shifting shifting, Gearboxes own, Behind empty, Behind laden, OptionalDouble axles) {

    /**
     * What is behind the axles, as {@link Haul} has it.
     *
     * @param wheel  how far round its wheels roll, in metres
     * @param road   what its wheels have to move, on the level
     * @param brakes how hard its wheels' brakes hold it, all the way on, in newtons
     * @param passes how much of what goes into the gearbox comes out at the wheels, a share of one
     */
    public record Behind(double wheel, Road road, double brakes, double passes) {
    }

    /** The gearboxes that can take all its engine gives, the one it comes with and of each other kind the lightest. */
    public List<Gearboxes> fitting() {
        final List<Gearboxes> all = Arrays.stream(Gearboxes.values()).filter(b -> b.fits(motor)).toList();
        return all.stream().filter(b -> b == own || !b.title().equals(own.title())
                && all.stream().filter(o -> o.title().equals(b.title())).findFirst().orElseThrow() == b).toList();
    }

    /** What {@code box} turns in it, {@code full} or not. */
    public Haul haul(final Gearboxes box, final boolean full) {
        final Behind behind = full ? laden : empty;
        return new Haul(axles.orElse(box.axles()), behind.wheel(), behind.road(), behind.brakes(), behind.passes());
    }
}
