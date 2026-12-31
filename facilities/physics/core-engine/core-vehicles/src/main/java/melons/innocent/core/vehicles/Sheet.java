package melons.innocent.core.vehicles;

import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.motion.Spot;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * A vehicle's sheet: the figures an engine goes by, and all it goes by. Its own nought is on the ground under the
 * middle of its front axle, or of its middle or its hitch where it has none; right is across, and ahead along. In
 * kilograms, metres, newtons, seconds and radians.
 *
 * <p>A kind of vehicle has one, with the figures usual for it, and a design of that kind says only where its own
 * differ: each of the ways here to change a sheet gives another and leaves the rest as it was. An engine cannot tell
 * whether there is a model of the vehicle yet, since it reads the same sheet either way.
 *
 * @param weight  how heavy it is
 * @param carried what holds it up
 * @param power   what drives it; nothing, of what is drawn
 * @param blocks  what it is run into as
 */
public record Sheet(Weight weight, Carried carried, Optional<Power> power, List<Block> blocks) {

    public Sheet {
        blocks = List.copyOf(blocks);
        if (blocks.isEmpty()) {
            throw new IllegalArgumentException("a vehicle is run into as something");
        }
        final Set<String> names = new HashSet<>();
        blocks.forEach(block -> {
            if (!names.add(block.name())) {
                throw new IllegalArgumentException("two boxes called " + block.name());
            }
        });
    }

    /** It as the car's engine knows a car; nothing, of what that cannot drive. */
    public Optional<Car> car() {
        return asCar().map(AsCar::car);
    }

    /** The same with the figures of {@code car} for its own, its boxes as long and as wide; refused, of no car. */
    public Sheet taking(final Car car) {
        return asCar().orElseThrow(() -> new IllegalStateException("it is no car")).taking(car);
    }

    private Optional<AsCar> asCar() {
        return carried instanceof Carried.OnWheels on && AsCar.fits(on) ? Optional.of(new AsCar(this, on))
                : Optional.empty();
    }

    /** It as the motorcycle's engine knows one; nothing, of what does not lean. */
    public Optional<Bike> bike() {
        return carried instanceof Carried.OnWheels on && on.leaning().isPresent() ? Optional.of(new AsBike(this, on)
                .bike()) : Optional.empty();
    }

    /** The same with the figures of {@code bike} for its own, reaching as far to either side; refused, of none. */
    public Sheet taking(final Bike bike) {
        if (!(carried instanceof Carried.OnWheels on) || on.leaning().isEmpty()) {
            throw new IllegalStateException("it is no motorcycle");
        }
        return new AsBike(this, on).taking(bike);
    }

    /** The same, all it may carry on it. */
    public Sheet laden() {
        return new Sheet(new Weight(weight.laden(), weight.ladenHigh(), weight.laden(), weight.ladenHigh(), weight
                .lumps()), carried instanceof Carried.OnWings by ? by.heavier(weight.laden() / weight.mass()) : carried,
                power, blocks);
    }

    /** The same on other tyres, one size to each axle from the front, the last for all those after. */
    public Sheet on(final List<Tyre> tyres) {
        if (!(carried instanceof Carried.OnWheels on)) {
            throw new IllegalStateException("it is not on wheels");
        }
        final List<Axle> axles = on.axles();
        return new Sheet(weight, on.with(IntStream.range(0, axles.size()).mapToObj(axle ->
                axles.get(axle).on(tyres.get(Math.min(axle, tyres.size() - 1)))).toList()), power, blocks);
    }

    /** The same, its boxes made to reach from {@code least} to {@code most}, each stretched with the rest. */
    public Sheet within(final Spot least, final Spot most) {
        final Spot from = least();
        final Spot size = most().minus(from);
        final Spot to = most.minus(least);
        return new Sheet(weight, carried, power, blocks.stream().map(block -> new Block(block.sort(), block.name(),
                stretched(block.least(), from, size, least, to), stretched(block.most(), from, size, least, to)))
                .toList());
    }

    private Spot stretched(final Spot spot, final Spot from, final Spot size, final Spot least, final Spot to) {
        return new Spot(least.across() + (spot.across() - from.across()) / size.across() * to.across(),
                least.up() + (spot.up() - from.up()) / size.up() * to.up(),
                least.along() + (spot.along() - from.along()) / size.along() * to.along());
    }

    /** The corner of the box round all its boxes furthest left, lowest and furthest back. */
    public Spot least() {
        return blocks.stream().map(Block::least).reduce((one, other) -> new Spot(Math.min(one.across(), other
                .across()), Math.min(one.up(), other.up()), Math.min(one.along(), other.along()))).orElseThrow();
    }

    /** The one opposite. */
    public Spot most() {
        return blocks.stream().map(Block::most).reduce((one, other) -> new Spot(Math.max(one.across(), other
                .across()), Math.max(one.up(), other.up()), Math.max(one.along(), other.along()))).orElseThrow();
    }
}
