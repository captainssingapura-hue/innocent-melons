package melons.innocent.sound.voices;

import java.util.List;

/**
 * A diesel's knock: each cylinder's fuel lights all at once, which strikes the engine from inside, and its block
 * rings; and what moves in it strikes too, fuel or none, while its gears and pumps whir on between. Louder the faster
 * it turns.
 *
 * @param loud   how loud it is at the limit, all its fuel burning
 * @param moving how much of that is there with no fuel burning, a share of one
 * @param idling how much of what the fuel adds is there at the idle's little fuel, a share of one
 * @param whirs  how loud its gears and pumps are at the limit, always there
 * @param notes  what the block rings at
 */
public record Knock(double loud, double moving, double idling, double whirs, List<Note> notes) {

    /**
     * One of the notes a block rings at.
     *
     * @param hertz the note
     * @param q     how sharply it rings
     * @param share how much of the knock is at it
     */
    public record Note(double hertz, double q, double share) {
        public Note {
            if (!(hertz > 0 && q > 0 && share > 0)) {
                throw new IllegalArgumentException("a note, heard: " + hertz + " Hz, " + q + ", " + share);
            }
        }
    }

    public Knock {
        notes = List.copyOf(notes);
        if (!(loud >= 0 && moving >= 0 && moving <= 1 && idling >= 0 && idling <= 1 && whirs >= 0) || notes.isEmpty()) {
            throw new IllegalArgumentException("a knock, and something it rings: " + loud + ", " + moving);
        }
    }

    /**
     * How hard a cylinder strikes, the engine turning {@code turning} of its limit, {@code fuel} of all it could burn
     * in it, or none at all if not {@code burning}.
     */
    double strikes(final double turning, final boolean burning, final double fuel) {
        final double added = burning ? idling + (1 - idling) * fuel : 0;
        return loud * turning * (moving + (1 - moving) * added);
    }
}
