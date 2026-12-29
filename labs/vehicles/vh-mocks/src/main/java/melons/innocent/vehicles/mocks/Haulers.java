package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/**
 * The sheets of what draws and carries along the high road, in metres, kilograms, newtons and radians: the American
 * ones with their engine under a bonnet, as the ones built are, whose axles, frame, cab and fifth wheel these are
 * where those have them; the European one with its cab over it, short, as its law has it.
 */
record Haulers() {

    /** How far apart two wheels side by side on one end of an axle are, middle to middle. */
    private static final double TWIN = 0.34;
    /** How wide everything on such a road may be, and how far behind its front axle a sleeper's cab ends. */
    private static final double WIDE = 2.48;

    /** Its front wheels brake as much of it as comes to them as it stops; what it draws, its own and its hitch's. */
    private Handling handling() {
        return new Handling(0.7, 0.1, 0.75, 6.5, 0.5, 2, 6, 0.25, true);
    }

    private Springs leaves(final double rate) {
        return new Springs(Springs.Hung.TOGETHER, rate, 20_000, 0.1, 0.1).on(new Dampers(0.35, 0.6, 0.06));
    }

    private Springs air() {
        return new Springs(Springs.Hung.TOGETHER, 260_000, 60_000, 0.1, 0.12).on(new Dampers(0.35, 0.55));
    }

    /** The bonneted one, its two driven axles {@code first} and a little more behind its front one. */
    private List<Axle> bonneted(final double first) {
        final Tyre tyre = new Tyre(0.505, 0.29);
        return List.of(new Axle(0, 2.08, tyre, leaves(204_000)).steered(Math.toRadians(40)),
                new Axle(first, 1.86, tyre, air()).twinned(TWIN).driven(true),
                new Axle(first + 1.295, 1.86, tyre, air()).twinned(TWIN).driven(true));
    }

    /** What hangs beside its frame on one side, as far out as {@code out}: its fuel, its steps. */
    private Block tanks(final String name, final int side, final double out, final double back, final double front) {
        final double in = 0.48;
        return new Block(Block.Sort.UNDER, name, new Spot(side < 0 ? -out : in, 0.38, back), new Spot(side < 0 ? -in
                : out, 1.02, front));
    }

    /** An American road tractor with a bed in its cab, its fifth wheel over its two driven axles. */
    Sheet americanTractor() {
        return new Sheet(new Weight(9_000, 1.15, 9_400, 1.17), new Carried.OnWheels(bonneted(5.2275), 0.54, handling(),
                true, Optional.empty(), List.of(new Hitch(5.825, 1.203, true, Hitch.Sort.PLATE))),
                Optional.of(new Power(370_000, 2.6, 5.5, 0.006).upTo(30)), List.of(
                        new Block(Block.Sort.UNDER, "frame", 0.9, 0.74, 1.03, -7.3, -0.45),
                        tanks("left tanks", -1, 1.13, -3.7, -1.9), tanks("right tanks", 1, 1.13, -3.7, -1.9),
                        new Block(Block.Sort.BODY, "bonnet", WIDE, 0.34, 2.03, -0.4, 1.31),
                        new Block(Block.Sort.CABIN, "cab", 2.08, 1.04, 4.02, -3.24, -0.4)));
    }

    /** The same truck longer, with a body 24 ft long of its own, and no bed in its cab. */
    Sheet americanTruck() {
        return new Sheet(new Weight(10_800, 1.25, 23_600, 1.85), new Carried.OnWheels(bonneted(6.21), 0.42, handling(),
                true, Optional.empty(), List.of(new Hitch(9.65, 0.75, true, Hitch.Sort.EYE))),
                Optional.of(new Power(370_000, 2.6, 6, 0.006).upTo(30)), List.of(
                        new Block(Block.Sort.UNDER, "frame", 0.9, 0.74, 1.03, -9.65, -0.45),
                        tanks("left tanks", -1, 1.13, -3.1, -0.95), tanks("right tanks", 1, 1.13, -3.1, -0.95),
                        new Block(Block.Sort.BODY, "bonnet", WIDE, 0.34, 2.03, -0.4, 1.31),
                        new Block(Block.Sort.CABIN, "cab", 2.08, 1.04, 2.86, -1.94, -0.4),
                        new Block(Block.Sort.LOAD, "body", 2.55, 1.12, 3.75, -9.6, -2.28)));
    }

    /** A European road tractor: two axles, and all of its cab over its engine and ahead of its bed. */
    Sheet europeanTractor() {
        final Tyre tyre = new Tyre(0.507, 0.31);
        return new Sheet(new Weight(8_000, 1.05, 8_200, 1.06), new Carried.OnWheels(List.of(
                new Axle(0, 2.05, tyre, leaves(230_000)).steered(Math.toRadians(48)),
                new Axle(3.7, 1.83, tyre, new Springs(Springs.Hung.TOGETHER, 420_000, 70_000, 0.1, 0.12).on(
                        new Dampers(0.35, 0.55))).twinned(TWIN).driven(true)), 0.68, handling(), true, Optional.empty(),
                List.of(new Hitch(3.1, 1.15, true, Hitch.Sort.PLATE))),
                Optional.of(new Power(350_000, 2.8, 5, 0.006).upTo(25)), List.of(
                        new Block(Block.Sort.UNDER, "frame", 0.86, 0.68, 1, -4.65, -0.87),
                        tanks("left tanks", -1, 1.2, -2.95, -0.95), tanks("right tanks", 1, 1.2, -2.95, -0.95),
                        new Block(Block.Sort.CABIN, "cab", 2.5, 0.36, 3.84, -0.86, 1.42)));
    }

    /**
     * An American semi-trailer: 53 ft of box on two axles far back, as the built one's frame has them, its nought at
     * its pin.
     */
    Sheet americanTrailer() {
        final Tyre tyre = new Tyre(0.52, 0.29);
        return new Sheet(new Weight(6_900, 1.6, 27_200, 2.1), new Carried.OnWheels(List.of(
                new Axle(13, 1.86, tyre, air()).twinned(TWIN), new Axle(14.245, 1.86, tyre, air()).twinned(TWIN)), 0.44,
                new Handling(0.7, 0.1, 0, 5.5, 0.5, 2, 6, 0.25), false, Optional.empty(), List.of(new Hitch(0, 1.203,
                        false, Hitch.Sort.PLATE))), Optional.empty(), List.of(
                        new Block(Block.Sort.UNDER, "frame", 0.95, 0.94, 1.25, -15.1, -3.6),
                        new Block(Block.Sort.UNDER, "legs", 1.7, 0.36, 1.25, -2.52, -2.28),
                        new Block(Block.Sort.LOAD, "box", 2.59, 1.25, 4.11, -15.24, 0.91)));
    }

    /** A European semi-trailer: 13.6 m of load behind curtains, on three axles under its back with a wide tyre each. */
    Sheet europeanTrailer() {
        final Tyre tyre = new Tyre(0.53, 0.385);
        return new Sheet(new Weight(6_800, 1.5, 32_000, 2.05), new Carried.OnWheels(List.of(
                new Axle(6.39, 2.04, tyre, air()), new Axle(7.7, 2.04, tyre, air()), new Axle(9.01, 2.04, tyre, air())),
                0.28, new Handling(0.7, 0.1, 0, 5.5, 0.5, 2, 6, 0.25), false, Optional.empty(), List.of(new Hitch(0,
                        1.15, false, Hitch.Sort.PLATE))), Optional.empty(), List.of(
                        new Block(Block.Sort.UNDER, "frame", 1, 0.86, 1.2, -11.9, -2.75),
                        new Block(Block.Sort.UNDER, "legs", 1.8, 0.36, 1.2, -2.68, -2.44),
                        new Block(Block.Sort.LOAD, "curtains", 2.55, 1.2, 4, -12, 1.6)));
    }

    /** A trailer drawn by its bar, which holds its own load up: a flat deck on two axles, with a crate on it. */
    Sheet deckTrailer() {
        final Tyre tyre = new Tyre(0.4, 0.24);
        final Springs springs = new Springs(Springs.Hung.TOGETHER, 180_000, 20_000, 0.08, 0.08).on(new Dampers(0.3, 0.5,
                0.06));
        return new Sheet(new Weight(4_200, 0.95, 10_000, 1.4), new Carried.OnWheels(List.of(
                new Axle(4.9, 1.85, tyre, springs), new Axle(5.85, 1.85, tyre, springs)), 0.12, new Handling(0.7, 0.1,
                        0, 5.5, 0.5, 2, 6, 0.25), false, Optional.empty(), List.of(new Hitch(0, 0.75, false, Hitch.Sort
                                .EYE))), Optional.empty(), List.of(
                        new Block(Block.Sort.UNDER, "drawbar", 0.9, 0.62, 0.84, -1.7, -0.12),
                        new Block(Block.Sort.UNDER, "deck", 2.5, 0.84, 1.02, -7.9, -1.7),
                        new Block(Block.Sort.LOAD, "crate", 1.9, 1.02, 2.3, -6.2, -3.4)));
    }
}
