package melons.innocent.frame.spec;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What a rigid truck's body is held by, on each rail's web outside, whatever the body: close behind the cab two
 * brackets it is bolted down to so that it can shift along the frame as that bends, and from there to the rails' ends
 * plates that its sills are welded to. In centimetres.
 *
 * <p>So another maker of such trucks asks for it: two that give in front, the rest rigid, three bolts to each plate;
 * all of them through the web, no hole nearer than 5.1 to a flange, none through the flanges. How big they are is
 * chosen, and where: between what is on the rails already, one plate ahead of the driven axles, one behind each, and
 * one near the rails' ends.
 *
 * @param brackets where it can shift, the front one first
 * @param plates   where it cannot, from the front
 */
public record BodyMounts(List<Bracket> brackets, List<Fixing> plates) {

    /** Where the brackets are, and the plate behind them. */
    private static final double FIRST = -270;
    private static final double SECOND = -325;
    private static final double THIRD = -388.7;
    /** How far ahead of the first driven axle a plate is, how far behind each, and how far ahead of the rails' ends. */
    private static final double AHEAD = 83;
    private static final double BEHIND = 7.2;
    private static final double END = 35;

    public BodyMounts {
        brackets = List.copyOf(brackets);
        plates = List.copyOf(plates);
    }

    /** The long rigid's, its driven {@code axles} there and its rails' ends at {@code back}. */
    public BodyMounts(final List<Double> axles, final double back) {
        this(List.of(new Bracket("first body bracket", FIRST), new Bracket("second body bracket", SECOND)),
                new Along(axles, back).plates());
    }

    /** Where each is along the frame, and how much of it that takes. */
    public List<Taken> taken() {
        return Stream.concat(brackets.stream().map(b -> new Taken(b.along(), b.wide())),
                plates.stream().map(p -> new Taken(p.along(), p.wide()))).toList();
    }

    /** Where the plates are for {@code axles} and rails that end at {@code back}. */
    private record Along(List<Double> axles, double back) {

        private List<Fixing> plates() {
            final List<Double> all = new ArrayList<>(List.of(THIRD, axles.getFirst() + AHEAD));
            axles.forEach(axle -> all.add(axle - BEHIND));
            all.add(back + END);
            final List<Fixing> plates = new ArrayList<>();
            for (final double along : all) {
                plates.add(new Fixing("body plate " + (plates.size() + 1), along));
            }
            return plates;
        }
    }

    /**
     * Some of the frame's length that is taken.
     *
     * @param along where its middle is
     * @param wide  how long it is
     */
    public record Taken(double along, double wide) {
    }

    /**
     * A bracket: a plate on the web, a ledge out from its top with a hole for the bolt, and a rib at either side.
     *
     * @param name  what it is called
     * @param along where its middle is along the frame
     * @param wide  how wide it is along that
     * @param low   how high its foot is over the ground
     * @param top   and its ledge
     * @param reach how far out from the web that goes
     * @param bolt  how far out the hole is
     * @param round how far round it is
     */
    public record Bracket(String name, double along, double wide, double low, double top, double reach, double bolt,
                          double round) {

        /** The long rigid's. */
        Bracket(final String name, final double along) {
            this(name, along, 10, 82, 99, 8.5, 4.7, 0.9);
        }
    }

    /**
     * A plate on the web.
     *
     * @param name  what it is called
     * @param along where its middle is along the frame
     * @param wide  how wide it is along that
     * @param low   how high its foot is over the ground
     * @param top   how high its top is
     * @param bolts how high its bolts are, in a row
     * @param apart how far each is from the next
     */
    public record Fixing(String name, double along, double wide, double low, double top, double bolts, double apart) {

        /** The long rigid's: 8 over the rail's top. */
        Fixing(final String name, final double along) {
            this(name, along, 22, 90.5, 110.5, 94.5, 7.5);
        }
    }
}
