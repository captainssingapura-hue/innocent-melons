package melons.innocent.core.driving.four;

import java.util.Optional;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.driving.balance.Met;
import melons.innocent.core.step.Explanation;

/** What the car's engine worked out for a tick: what each wheel carried, what held it back, its body, what it met. */
public sealed interface Why extends Explanation<Machine> {

    /**
     * All of it, explaining on.
     *
     * @param loads  what each wheel carries, at the tick's end
     * @param travel how far each spring is pressed in
     * @param bound  what held it back from what it was asked, if anything did
     * @param across how hard its tyres pull it across to the right, a second each second
     * @param ahead  how hard they push it along
     * @param roll   how far its body rolls, to the right as it is more, in radians
     * @param pitch  how far it pitches, nose up as it is more
     * @param met    the edge it came to, if any
     */
    record Worked(Loads loads, Travel travel, Bound bound, double across, double ahead, double roll, double pitch,
                  Optional<Met> met) implements Why {
    }

    /** Nothing, explaining off: the one empty explanation. */
    enum Unsaid implements Why {
        UNSAID
    }
}
