package melons.innocent.frame.truck.spec;

import melons.innocent.frame.existences.FrameParts;

import java.util.List;

/**
 * What a truck's exhaust is carried by, all on its right rail: an arm out from it at either end of the box its gas is
 * cleaned in, and what holds the pipe on from there, in under the rail.
 *
 * @param arms  the arms, the front one first
 * @param pipes what holds the pipe, from the front
 */
public record ExhaustMounts(List<Arm> arms, List<HungRing> pipes) {

    /** How far round the pipe is: 5 in across. */
    private static final double TAILPIPE = 6.35;
    /** Where the pipe is held first, and the most it goes from there unheld. */
    private static final double FIRST = -236;
    private static final double FAR = 200;

    public ExhaustMounts {
        arms = List.copyOf(arms);
        pipes = List.copyOf(pipes);
    }

    /**
     * The long tractor's, its first driven axle at {@code axle}: the box close behind the front wheel, as its maker's
     * drawing has it, and the pipe from there back to ahead of that axle's tyres, held at both ends and, where that is
     * long, halfway.
     */
    public ExhaustMounts(final double axle) {
        this(List.of(new Arm("front", -92, -1), new Arm("rear", -178, 1)), FIRST - axle - 112 <= FAR
                ? List.of(new TailRing("front", FIRST).ring(), new TailRing("rear", axle + 112).ring())
                : List.of(new TailRing("front", FIRST).ring(), new TailRing("middle", (FIRST + axle + 112) / 2).ring(),
                        new TailRing("rear", axle + 112).ring()));
    }

    /**
     * A place seen from behind.
     *
     * @param out how far out from the frame's middle it is
     * @param up  how high over the ground
     */
    public record Place(double out, double up) {
    }

    /**
     * A plate on the rail's web.
     *
     * @param length how long it is along the frame
     * @param down   how far down from its top it reaches
     */
    public record Foot(double length, double down) {
    }

    /**
     * A plate across from the rail with another along the rail's web to bolt it by, that beside the box.
     *
     * @param name  what it is called
     * @param along where its face toward the box is along the frame, ahead of the front axle
     * @param box   which way from there the box is: 1 ahead of it, -1 behind
     * @param foot  its plate on the web
     * @param top   how high its top is over the ground
     * @param out   how far out from the frame's middle it reaches
     * @param tip   how high it is there
     * @param held  where the middle of what is bolted to it is, out and over the ground
     */
    public record Arm(String name, double along, int box, Foot foot, double top, double out, double tip,
                      Place held) {

        /** The long tractor's. */
        Arm(final String which, final double along, final int box) {
            this(which + " exhaust box bracket", along, box, new Foot(16, 23), 100, 108, 11, new Place(83, 90.5));
        }
    }

    /** Where a ring round the tailpipe is. */
    private record TailRing(String which, double along) {

        private HungRing ring() {
            return new HungRing(which + " tailpipe bracket", new FrameParts.ExhaustBracket(), 1, along,
                    new Place(34, 60), TAILPIPE, 96, new Foot(6, 39));
        }
    }
}
