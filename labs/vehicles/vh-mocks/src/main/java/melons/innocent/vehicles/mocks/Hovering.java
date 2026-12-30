package melons.innocent.vehicles.mocks;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Electric;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The sheet of what stands in the air on rotors made fast to it, in metres, kilograms, newtons and radians. */
record Hovering() {

    /** How far each rotor is from its middle, across and along; how high; and how far a hoop goes round one. */
    private static final double OUT = 1.5;
    private static final double HIGH = 1.98;
    private static final double HOOP = 1.25;
    /** How far a rotor leans the way round that helps it turn the whole. */
    private static final double LEANS = 0.07;

    /**
     * One that carries whoever flies it and nobody else: a seat in the open, an engine and a generator behind that, a
     * frame over both, a rotor in a hoop at each corner of it, and two skids to stand on. It has no wheels.
     */
    Sheet quadrotor() {
        final List<Fan> fans = new ArrayList<>();
        final List<Block> blocks = new ArrayList<>(List.of(
                new Block(Block.Sort.BODY, "pod", 0.76, 0.3, 0.8, -1.25, 1.25),
                new Block(Block.Sort.RIDER, "rider", 0.6, 0.8, 1.72, -0.36, 0.3),
                new Block(Block.Sort.UNDER, "engine", 0.76, 0.8, 1.3, -1.25, -0.46),
                new Block(Block.Sort.UNDER, "frame", 0.5, 1.84, 2, -1.7, 1.7),
                new Block(Block.Sort.UNDER, "left skid", new Spot(-1.05, 0, -1.2), new Spot(-0.95, 0.08, 1.2)),
                new Block(Block.Sort.UNDER, "right skid", new Spot(0.95, 0, -1.2), new Spot(1.05, 0.08, 1.2))));
        for (final int along : new int[] {1, -1}) {
            for (final int across : new int[] {-1, 1}) {
                final int way = across * along;
                final Spot out = new Spot(across, 0, along).unit();
                fans.add(new Fan(new Spot(across * OUT, HIGH, along * OUT), new Spot(0, 1, 0).plus(new Spot(-out
                        .along(), 0, out.across()).times(LEANS * way)).unit(), 1.2, 3, 0.36, 0.23, way, 14, 1.3, 240));
                blocks.add(new Block(Block.Sort.WING, (along > 0 ? "front " : "back ") + (across > 0 ? "right" : "left")
                        + " hoop", new Spot(across * OUT - HOOP, 1.88, along * OUT - HOOP), new Spot(across * OUT
                                + HOOP, 2.06, along * OUT + HOOP)));
            }
        }
        return new Sheet(new Weight(420, 0.95, 440, 0.95), new Carried.ByFans(fans, new Flown(25, 8, 10, 4, 3, 1, Math
                .toRadians(28)), Optional.of(fed())), Optional.of(new Power(95_000, 0, 1.6, 0)), blocks);
    }

    /**
     * A battery of 2 kWh, which is some two minutes in the air and hardly climbs; and thirty litres of petrol.
     */
    private Electric fed() {
        return new Electric(7.2e6, 52_000, 90_000, 15_000, 0.94, 0.93, 22);
    }
}
