package melons.innocent.core.vehicles;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Sheets to try: plain ones, of nothing there is. */
record Samples() {

    private static final Tyre TYRE = new Tyre(0.4, 0.25);
    private static final Springs SPRUNG = new Springs(Springs.Hung.APART, 30_000, 20_000, 0.1, 0.1);

    /** On two axles, or as many as {@code backs} says one behind another. */
    Sheet car(final double... backs) {
        final List<Axle> axles = new ArrayList<>(List.of(new Axle(0, 1.6, TYRE, SPRUNG).steered(0.6)));
        for (final double back : backs) {
            axles.add(new Axle(back, 1.6, TYRE, SPRUNG).driven(true));
        }
        return new Sheet(new Weight(1_800, 0.7, 2_400, 0.8), new Carried.OnWheels(axles, 0.55, new Handling(0.9, 9),
                false), Optional.of(new Power(150_000, 5, 0.8, 0.012)), List.of(
                        new Block(Block.Sort.BODY, "body", 1.8, 0.25, 1, -3.6, 0.9),
                        new Block(Block.Sort.CABIN, "cabin", 1.6, 1, 1.7, -3, -0.8)));
    }

    Sheet bike() {
        final Springs fork = new Springs(Springs.Hung.APART, 15_000, 0, 0.08, 0.05);
        return new Sheet(new Weight(300, 0.65, 480, 0.75), new Carried.OnWheels(List.of(
                new Axle(0, List.of(0.0), TYRE, false, false, 0.6, fork),
                new Axle(1.5, List.of(0.0), TYRE, true, false, 0, fork)), 0.5, new Handling(1, 9), false,
                Optional.of(new Leaning(7, 15, 1, 2, 2.6, 0.8, 0.5, 1.07)), List.of()),
                Optional.of(new Power(70_000, 9, 0.5, 0.02)), List.of(new Block(Block.Sort.BODY, "body", 0.8, 0.15, 1,
                        -1.9, 0.3)));
    }
}
