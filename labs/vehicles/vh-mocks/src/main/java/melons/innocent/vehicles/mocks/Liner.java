package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What one airliner's shape has of its own beside what its sheet says, in centimetres.
 *
 * @param tube   its body, whose sixth ring from behind is where its flight deck begins, and whose eighth and ninth have
 *               the windows before that between them
 * @param deck   how far its flight deck is from where that of the one with one aisle is
 * @param roomy  how many times as wide it is there
 * @param belly  what is under its body, where its wings go through it and its wheels are folded away
 * @param foot   what its fin grows out of
 * @param cabins its windows and doors, deck by deck, the lowest first
 * @param jet    its engines
 * @param wheels its wheels, leg by leg as its sheet has those
 * @param roots  its wings' roots, deeper behind than a plain taper has them: where round each its corners are, as a
 * share
 *               of its depth back and of its thickness up, the first at the body and the next further out
 * @param tips   its wings' tips, cut by cut
 * @param tail   where the lamp at its tail is
 * @param under  what its flight deck's body is only a hump on, if it is
 */
record Liner(Tube tube, Vec3 deck, double roomy, List<Rib> belly, List<Rib> foot, List<Cabin> cabins,
             Jet jet, List<Wheels> wheels, List<Root> roots, List<Tip> tips, Vec3 tail, Optional<Hull> under) {

    /** One without a hump. */
    Liner(final Tube tube, final Vec3 deck, final double roomy, final List<Rib> belly, final List<Rib> foot,
          final Cabin cabin, final Jet jet, final List<Wheels> wheels, final List<Root> roots, final List<Tip> tips,
          final Vec3 tail) {
        this(tube, deck, roomy, belly, foot, List.of(cabin), jet, wheels, roots, tips, tail,
                Optional.empty());
    }

    /**
     * A body with a hump on it.
     *
     * @param tube  it
     * @param cabin its windows and doors
     */
    record Hull(Tube tube, Cabin cabin) {
    }

    /**
     * What is let into its sides.
     *
     * @param from  where its rows of windows begin
     * @param to    and end
     * @param apart how far one is from the next
     * @param tall  how far each reaches up and down
     * @param high  how high over its tube's middle they are, of how far that reaches up
     * @param doors where its doors are
     * @param wide  how far those reach to and fro
     * @param top   the corner of its tube their tops are at, counted from straight up; between two, part of the way
     * @param foot  and that their feet are at
     */
    record Cabin(double from, double to, double apart, double tall, double high, List<Double> doors, double wide,
                 double top, double foot) {

        /** One whose windows are a little over the middle. */
        Cabin(final double from, final double to, final double apart, final double tall, final List<Double> doors,
              final double wide, final int top, final int foot) {
            this(from, to, apart, tall, 0.19, doors, wide, top, foot);
        }

        /** Whether there is a door in the way of a window there. */
        boolean kept(final double along) {
            return doors.stream().anyMatch(door -> Math.abs(door - along) < wide + 18);
        }
    }

    /**
     * An engine's cowl.
     *
     * @param back  how far behind the fan it ends
     * @param front and how far before it begins
     */
    record Jet(double back, double front) {
    }

    /**
     * The wheels of one leg.
     *
     * @param called what the leg is called
     * @param wide   how wide each tyre is
     * @param apart  how far each is from the middle of its axle
     */
    record Wheels(String called, double wide, double apart) {
    }

    /**
     * A wing's root cut across.
     *
     * @param share how far out
     * @param last  how far back it reaches, as a share of the depth there
     * @param thick how thick it is, as another
     */
    record Root(double share, double last, double thick) {
    }

    /**
     * A wing's tip cut across, from where the wing ends.
     *
     * @param out   how much further out
     * @param up    and up
     * @param back  and back
     * @param deep  how deep it is, as a share of the wing's end
     * @param leans how far it stands up, in radians
     */
    record Tip(double out, double up, double back, double deep, double leans) {
    }
}
