package melons.innocent.lifts.scene;

import melons.innocent.core.moving.Pose;
import melons.innocent.core.moving.Posing;
import melons.innocent.lifts.dispatch.Requests;
import melons.innocent.lifts.motion.Going;

/**
 * All that is kept of a lift: its pose, which is all its construction reads; how its car goes, which its motion reads
 * and writes; and what it has been asked and not yet done, which is its dispatch's.
 *
 * @param pose     how far each of its parts has slid
 * @param going    how its car goes
 * @param requests the landings it is wanted at
 * @param way      which way it last went: one, up; less than nothing, down; nothing, neither
 */
public record LiftState(Pose pose, Going going, Requests requests, int way) implements Posing {

    /** The same, asked to come to {@code landing} too. */
    LiftState asked(final int landing) {
        return new LiftState(pose, going, requests.with(landing), way);
    }
}
