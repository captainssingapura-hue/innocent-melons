package melons.innocent.frame.truck.spec;

import java.util.List;

/**
 * What a truck's cab is held by, on each rail's web outside: ahead a bracket its rubber mount is bolted down on, for
 * the cab to tip about; and close behind the cab one that an air spring stands on, and that a damper's foot is bolted
 * to beside it. The same on every truck, whatever it carries, but for how long its cab is. In centimetres.
 *
 * <p>So the reference has it: one rubber mount a side ahead, on a bracket on the web; two air springs and two dampers
 * behind, the dampers outside the rails. Where they are is chosen, in what is free: between the front springs'
 * hangers and dampers, and, the rails straight again behind where they come in, between the cab's back and the tanks.
 * How big they are is chosen too. Behind a cab with a bed the tanks are beside the rails, so what is there is inside
 * them.
 *
 * @param front the one ahead
 * @param rear  the one behind
 */
public record CabMounts(LedgeBracket front, SpringArm rear) {

    private static final String REAR = "rear cab bracket";

    /** Those of a truck with a cab of a {@code kind}. */
    CabMounts(final CabKind kind) {
        this(new LedgeBracket("front cab bracket", -46, 13, 82, 108, 18, 11.5, 0.9), kind == CabKind.DAY
                ? new SpringArm(new LedgeBracket(REAR, -206, 11.5, 76, 94, 21.2, 13.7, 0.6), 80, 68, 84, 4.2, 0.6)
                : new SpringArm(new LedgeBracket(REAR, -339.5, 11.5, 76, 94, 23.7, 16.5, 0.6, true), 80, 14, 84, 4.2,
                        0.6));
    }

    /** Where each is along the frame, and how much of it that takes. */
    public List<BodyMounts.Taken> taken() {
        return List.of(new BodyMounts.Taken(front.along(), front.wide()),
                new BodyMounts.Taken(rear.ledge().along(), rear.ledge().wide()));
    }

    /**
     * What an air spring stands on: a ledge, and down from the end of that a plate with a stud out of it.
     *
     * @param ledge the ledge, its hole the spring's
     * @param low   how high the foot of the plate at its end is
     * @param out   how far out from the frame's middle the middle of the eye on the stud is
     * @param up    how high that is
     * @param eye   how wide the eye is, with what is left either side
     * @param stud  how far round the stud is
     */
    public record SpringArm(LedgeBracket ledge, double low, double out, double up, double eye, double stud) {
    }
}
