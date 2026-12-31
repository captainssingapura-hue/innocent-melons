package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Airspeeds;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Piston;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;

/** The sheet of what flies on wings any way up, in metres, kilograms, newtons and radians, said level as it flies. */
record Tumbling() {

    /** How high its wings are, and how far they reach to either side. */
    private static final double HIGH = 1.02;
    private static final double REACH = 4;
    private static final double WATTS = 224_000;

    /**
     * One for two, one behind the other: the figures of an Extra 300L. As published: how far its wings reach and how
     * large they are, how long it is, how heavy, its power, how fast it stalls, rolls and is never to go, and how much
     * it bears. Its propeller, its tail, its wheels and how it is balanced are estimates, and so is what the air makes
     * of it. Its wings are the same over and under, and lift as well upside down.
     */
    Sheet aerobatic() {
        final Feathered propeller = new Feathered(new Fan(new Spot(0, 1.22, 2.28), new Spot(0, 0, 1), 1, 3, 0.45, 0, -1,
                35, 3, 2_500), 0.7, 283);
        return new Sheet(new Weight(820, 1.16, 950, 1.16, List.of(new Lump("left wing", 55, new Spot(-1.7, HIGH, 0)),
                new Lump("right wing", 55, new Spot(1.7, HIGH, 0)), new Lump("tank", 80, new Spot(0, 1, 0.3)),
                new Lump("the two in it", 160, new Spot(0, 1.15, -0.7)),
                new Lump("tail", 16, new Spot(0, 1.4, -4.1)))), new Carried.OnWings(wings(), List.of(propeller), new
                        Airspeeds(31, 31, 47, 82, 113), new Flown(113, 1, 1, 12, 9, 0.6, Math.toRadians(20), Math
                                .toRadians(50)), new Piston(WATTS, 120), legs(), 10), Optional.of(new Power(WATTS, 0,
                                        0.25, 0)), Stream.of(body(), surfaces(), wheels()).flatMap(List::stream)
                                                .toList());
    }

    /** Two under its front, sprung, and a little one at its tail that the pedals steer. */
    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-0.95, 0.2, 0.72), 0.2, 0.06, 0.14, false, true), new Leg(new Spot(0.95, 0.2,
                0.72), 0.2, 0.06, 0.14, false, true), new Leg(new Spot(0, 0.92, -4.1), 0.08, 0.03, 0.07, true, false));
    }

    private List<Wing> wings() {
        final Section alike = new Section(6, 0, Math.toRadians(20), 0.0085, 0);
        final Section plain = new Section(5.7, 0, Math.toRadians(16), 0.0095, 0);
        return List.of(new Wing(new Spot(0, HIGH, 0.04), new Spot(REACH, HIGH, 0.04), 1.7, 0.95, 0, alike, true, false,
                List.of(new Hinge(Hinge.By.ROLL, 0.16, 0.98, 0.3, Math.toRadians(26), Math.toRadians(26)))),
                new Wing(new Spot(0, 1.32, -3.95), new Spot(1.6, 1.32, -4.05), 1, 0.68, 0, plain, true, true, List.of(
                        new Hinge(Hinge.By.PITCH, 0.06, 1, 0.5, Math.toRadians(27), Math.toRadians(27)))),
                new Wing(new Spot(0, 1.1, -3.95), new Spot(0, 2.5, -4.2), 1.25, 0.7, 0, plain, false, true, List.of(new
                        Hinge(Hinge.By.YAW, 0.02, 1, 0.58, Math.toRadians(30), Math.toRadians(30)))));
    }

    private List<Block> body() {
        return List.of(new Block(Block.Sort.CABIN, "cockpit", 0.76, 0.72, 1.86, -1.95, 0.75),
                new Block(Block.Sort.BODY, "nose", 0.84, 0.78, 1.52, 0.75, 2.62),
                new Block(Block.Sort.BODY, "hind body", 0.5, 0.86, 1.46, -3.9, -1.95),
                new Block(Block.Sort.BODY, "tail", 0.4, 1.06, 1.46, -4.6, -3.9));
    }

    private List<Block> surfaces() {
        return List.of(new Block(Block.Sort.WING, "left wing", new Spot(-REACH, 0.92, -1.24), new Spot(-0.38, 1.14,
                0.47)), new Block(Block.Sort.WING, "right wing", new Spot(0.38, 0.92, -1.24), new Spot(REACH, 1.14,
                        0.47)),
                new Block(Block.Sort.WING, "left tailplane", new Spot(-1.6, 1.26, -4.7), new Spot(-0.25, 1.38, -3.7)),
                new Block(Block.Sort.WING, "right tailplane", new Spot(0.25, 1.26, -4.7), new Spot(1.6, 1.38, -3.7)),
                new Block(Block.Sort.WING, "fin", 0.12, 1.46, 2.5, -4.89, -3.65));
    }

    private List<Block> wheels() {
        return List.of(new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.02, 0, 0.52), new Spot(-0.88, 0.4, 0.92)),
                new Block(Block.Sort.UNDER, "right wheel", new Spot(0.88, 0, 0.52), new Spot(1.02, 0.4, 0.92)),
                new Block(Block.Sort.UNDER, "tail wheel", 0.07, 0.84, 1, -4.18, -4.02));
    }
}
