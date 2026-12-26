package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Explanation;

import java.util.List;

/**
 * What the walking engine worked out for a walker in a tick: one of the ways it can come out, each with the
 * figures it came by.
 */
public sealed interface Stride extends Explanation<Walker> {

    /**
     * On its feet, going along what it stands on.
     *
     * @param on    what it stands on
     * @param grade how steep that is there: rise over run
     * @param asked how it was asked to go, against what it stands on
     * @param came  how it came to go, against what it stands on, eased toward what was asked as its footing lets
     * @param rose  how far its feet rose in the tick: down, where less than nothing
     */
    record Afoot(String on, double grade, Spot asked, Spot came, double rose) implements Stride {
    }

    /**
     * It would have gone where it cannot, and stayed where it was, carried only by what it stands on.
     *
     * @param by  what refused it
     * @param why how, in words
     */
    record Refused(String by, String why) implements Stride {
    }

    /**
     * It jumped: one push of its legs, shared between along the ground and upward.
     *
     * @param from   what it left
     * @param share  how much of all its legs can give this jump had, of one, by how long it was gathered
     * @param budget the energy this jump had, to each kilogram of it
     * @param along  the going the push gave it along the ground, toward what it was asked for
     * @param up     the going the push gave it upward, with all that was left
     */
    record Jumped(String from, double share, double budget, Spot along, double up) implements Stride {
    }

    /**
     * It walked off an edge: nothing was under it within a step.
     *
     * @param from what it left
     */
    record SteppedOff(String from) implements Stride {
    }

    /**
     * In the air: pulled down, keeping its way.
     *
     * @param gained  how its going changed in the tick
     * @param reached how far its feet are reached off the path of its jump
     */
    record Aloft(Spot gained, Spot reached) implements Stride {
    }

    /**
     * It came down on something.
     *
     * @param on   what it came down on
     * @param fell how fast it was coming down, against that
     */
    record CameDown(String on, double fell) implements Stride {
    }

    /**
     * Carried by its jets: a held hover, going as it is asked and staying where it is asked nothing.
     *
     * @param gear  the gear its jets are in
     * @param asked how it was asked to go, over the ground and up or down
     * @param came  how it came to go, eased toward what was asked
     */
    record Jetted(Gear gear, Spot asked, Spot came) implements Stride {
    }

    /**
     * The first correction: its stepping put right for what stood in its path.
     *
     * @param regular what the regular stepping had worked out
     * @param met     what it met
     * @param lost    the going taken away, which was into what it met
     */
    record Barred(Stride regular, List<String> met, Spot lost) implements Stride {
    }

    /** The one empty explanation, given every time while explaining is off. */
    enum Unsaid implements Stride {
        UNSAID
    }
}
