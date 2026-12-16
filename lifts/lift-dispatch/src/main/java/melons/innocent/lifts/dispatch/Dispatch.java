package melons.innocent.lifts.dispatch;

import java.util.Optional;

/**
 * Who says where a car goes next, of what it has been asked: it knows nothing of how it was asked or how a car moves.
 */
public interface Dispatch {

    /**
     * Where a car that stands at landing {@code at} goes next; nothing, where nobody wants it elsewhere.
     *
     * @param requests what it has been asked
     * @param at       where it stands
     * @param way      which way it last went: one, up; less than nothing, down; nothing, neither
     */
    Optional<Next> next(Requests requests, int at, int way);

    /**
     * Where to, and which way that is.
     *
     * @param to  the landing
     * @param way one, up; less than nothing, down
     */
    record Next(int to, int way) {
    }
}
