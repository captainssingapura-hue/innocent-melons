package melons.innocent.sound.voices;

import melons.innocent.sound.core.Rate;

import java.util.ArrayList;
import java.util.List;

/** A diesel's block ringing as it is struck: a filter for each of its notes, their memories one after another. */
final class Ringing {

    /** How much of a strike is one clean blow, the rest rough. */
    private static final double CLEAN = 0.5;

    private final Knock knock;
    private final List<Knock.Note> notes;
    private final List<Filter> filters = new ArrayList<>();
    private final int from;

    /** The notes of {@code knock} at {@code rate}, their memory from slot {@code from} on. */
    Ringing(final Knock knock, final Rate rate, final int from) {
        this.knock = knock;
        this.notes = knock.notes();
        this.from = from;
        notes.forEach(note -> filters.add(new Filter(note.hertz(), note.q(), rate)));
    }

    /** How many places of a voice's memory it takes. */
    int memory() {
        return 2 * notes.size();
    }

    /**
     * What is heard, struck as hard as {@code struck} and turning {@code turning} of its limit, roughly as {@code
     * chance} has it from minus one to one.
     */
    double rung(final double struck, final double turning, final double chance, final double[] memory) {
        final double blow = struck * (CLEAN + (1 - CLEAN) * 2 * chance) + knock.whirs() * turning * chance;
        double heard = 0;
        for (int k = 0; k < notes.size(); k++) {
            heard += notes.get(k).share() * filters.get(k).band(blow, memory, from + 2 * k);
        }
        return heard;
    }
}
