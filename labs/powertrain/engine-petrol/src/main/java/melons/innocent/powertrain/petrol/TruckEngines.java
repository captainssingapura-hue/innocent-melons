package melons.innocent.powertrain.petrol;

import java.util.List;
import java.util.Optional;

/**
 * The engines heavy pickups and trucks have, which the GLM's range has none like ({@link EngineRange}). So far one: a
 * petrol V8 of 7.3 litres after the one a heavy American pickup is sold with, its camshaft in its block, its valves
 * worked by pushrods, two to a cylinder; its block and crank of iron and steel, its heads and pistons of aluminium.
 *
 * <p>As published for it: 107.2 by 101 mm; cylinders 4.53 in apart; its deck 9.65 in over the crank and its camshaft
 * 5.433 in; rods 6.319 in long; main journals 2.66 in across, crankpins 2.086, gudgeon pins 0.99, the camshaft's
 * journals 60 mm; valves of 2.17 and 1.67 in, lifted 0.539 and 0.595 in, leaning 8.8 degrees; rockers of 1.8 to 1;
 * lifters 0.842 in across; chambers of 62.4 cc; a compression of 10.5; firing 1-5-4-8-6-3-7-2. Its pistons' crowns
 * come level with its deck, which with those gives how far a piston's pin is under its crown. How far one bank is set
 * back from the other is an estimate, as wide as a rod.
 */
public record TruckEngines() {
    private static final double INCH = 2.54;

    /** The petrol V8 of 7.3 litres. */
    public EngineFigures v8() {
        final double deck = 9.65 * INCH;
        final double rod = 6.319 * INCH;
        final double stroke = 10.1;
        final PushrodFigures.Journals journals = new PushrodFigures.Journals(2.66 * INCH / 2, 2.086 * INCH / 2,
                0.99 * INCH / 2, 3.0);
        final PushrodFigures.Valves valves = new PushrodFigures.Valves(2.17 * INCH, 1.67 * INCH, 0.539 * INCH,
                0.595 * INCH, 8.8, 1.8);
        return new EngineFigures("Pushrod V8", 2, 90, 4, 10.72, stroke, 4.53 * INCH, 2.4, rod,
                deck - stroke / 2 - rod, Optional.of(new PushrodFigures(5.433 * INCH, journals, valves,
                0.842 * INCH / 2, 62.4, 10.5, List.of(1, 5, 4, 8, 6, 3, 7, 2))));
    }

    /** Every one of them. */
    public List<EngineFigures> all() {
        return List.of(v8());
    }
}
