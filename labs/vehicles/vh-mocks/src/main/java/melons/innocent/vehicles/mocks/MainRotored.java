package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Fin;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hub;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;

/** The sheet of what flies on one large rotor and a small one at its tail, in metres, kilograms, newtons, radians. */
record MainRotored() {

    /** Where the large rotor's hub is, how far its blades reach, and how far its shaft leans ahead. */
    private static final double HIGH = 3.76;
    private static final double AHEAD = 0.3;
    private static final double REACH = 8.18;
    private static final double LEANS = 0.052;
    /** How far the small one leans over, which lifts the tail a little. */
    private static final double CANTED = Math.toRadians(20);

    /**
     * One for two at its controls, a crew and eleven more, on two turbines: the figures of a Black Hawk (UH-60M). As
     * published: its rotors' reach and blades, its length, width and height, its greatest weight, its engines' power,
     * how fast it goes and climbs. Its blades' width, how fast they turn, what its gearbox bears and its fuel are from
     * memory; how it is balanced, sprung and damped, and what the air makes of it, are estimates.
     */
    Sheet helicopter() {
        final Fan main = new Fan(new Spot(0, HIGH, AHEAD), new Spot(0, Math.cos(LEANS), Math.sin(LEANS)), REACH, 4,
                2.11, -0.05, -1, 850, 9_500, 94_000);
        final Fan tail = new Fan(new Spot(0.75, 3.45, -9.6), new Spot(Math.cos(CANTED), Math.sin(CANTED), 0), 1.675, 4,
                0.99, 0, 1, 120, 30, 9_000);
        final Turbine fed = new Turbine(2, 1_418_000, 2_535_000, 1_090);
        return new Sheet(new Weight(7_300, 1.9, 9_979, 1.8, List.of(new Lump("engines", 1_100, new Spot(0, 2.7,
                -0.4)), new Lump("tail", 300, new Spot(0, 1.9, -6)), new Lump("fuel", 1_000, new Spot(0, 1, -1.9)))),
                new Carried.ByMainAndTail(new Feathered(main, 0.38, 27), new Hub(0.2, 215_000, 0.072, 0.3),
                        new Feathered(tail, 0.42, 124.6), List.of(new Fin(new Spot(0, 2.8, -9.2), new Spot(1, 0, 0),
                                3)),
                        new Flown(81.7, 15, 18, 8.4, 5, 0.6, Math.toRadians(20), Math.toRadians(38)), fed),
                                Optional.of(new Power(fed .limit(), 0, 3.3, 0)), Stream.concat(body().stream(),
                                        round().stream()).toList());
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "cockpit", 2, 0.45, 2.2, 3, 5.37),
                new Block(Block.Sort.BODY, "cabin", 2.36, 0.42, 2.3, -2.6, 3),
                new Block(Block.Sort.UNDER, "engines", 2.2, 2.3, 3.15, -2.4, 1.6),
                new Block(Block.Sort.UNDER, "mast", 0.4, 3.15, 3.7, 0.1, 0.5),
                new Block(Block.Sort.WING, "tail boom", 0.8, 1.2, 2.2, -8.3, -2.6),
                new Block(Block.Sort.WING, "fin", 0.3, 1.4, 3.9, -9.9, -8.3),
                new Block(Block.Sort.WING, "tailplane", 4.4, 1.22, 1.38, -9.4, -8.3),
                new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.5, 0, 0.87), new Spot(-1.2, 0.66, 1.53)),
                new Block(Block.Sort.UNDER, "right wheel", new Spot(1.2, 0, 0.87), new Spot(1.5, 0.66, 1.53)),
                new Block(Block.Sort.UNDER, "tail wheel", 0.2, 0, 0.42, -7.81, -7.39));
    }

    /** What the rotors go round in, which is run into as they are. */
    private List<Block> round() {
        final double in = 5.8;
        final double out = 8;
        final double half = 4;
        final double low = 3.7;
        final double high = 3.9;
        return List.of(new Block(Block.Sort.WING, "rotor", 2 * in, low, high, AHEAD - in, AHEAD + in),
                new Block(Block.Sort.WING, "rotor ahead", 2 * half, low, high, AHEAD + in, AHEAD + out),
                new Block(Block.Sort.WING, "rotor behind", 2 * half, low, high, AHEAD - out, AHEAD - in),
                new Block(Block.Sort.WING, "rotor left", new Spot(-out, low, AHEAD - half), new Spot(-in, high, AHEAD
                        + half)),
                new Block(Block.Sort.WING, "rotor right", new Spot(in, low, AHEAD - half), new Spot(out, high, AHEAD
                        + half)),
                new Block(Block.Sort.WING, "tail rotor", new Spot(0.4, 1.8, -11.28), new Spot(1.34, 5.1, -7.92)));
    }
}
