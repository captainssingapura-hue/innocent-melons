package melons.innocent.extended.belts;

import com.example.fxsuite.vulkan.space.Turned;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * Where a belt on an engine's front runs, in a frame of its own: about the crank's line where the block begins, to the
 * right, up and ahead, tipped as the engine is.
 *
 * @param wide  how wide the belt is
 * @param rim   how wide the pulleys it runs on are
 * @param ahead how far ahead its middle is
 * @param all   what it runs round, in the order it comes to them, round to the left
 */
public record BeltLayout(double wide, double rim, double ahead, List<Turned> all) {

    /** How thick a belt is, ribs and all. */
    public static final double THICK = 0.45;

    /** What a belt runs round. */
    public enum What { CRANK, IDLER, ALTERNATOR, UPPER_IDLER, PUMP, COMPRESSOR, TENSIONER, STEERING, FAN }

    /**
     * Something the belt runs round.
     *
     * @param what   what it is
     * @param at     where its middle is
     * @param round  how far round it is where the belt lies
     * @param backed whether the belt's back is on it
     */
    public record Turned(What what, Spot at, double round, boolean backed) {
    }

    public BeltLayout {
        all = List.copyOf(all);
    }

    /** What of it is {@code what}. */
    public Turned of(final What what) {
        return all.stream().filter(t -> t.what() == what).findFirst().orElseThrow();
    }

    public Turned crank() {
        return of(What.CRANK);
    }

    public Turned alternator() {
        return of(What.ALTERNATOR);
    }

    public Turned pump() {
        return of(What.PUMP);
    }

    public Turned compressor() {
        return of(What.COMPRESSOR);
    }

    /** How many times {@code turned} goes round to the crank's once: less than nought, the other way. */
    public double faster(final Turned turned) {
        final double more = THICK / 2 + 0.02;
        return (crank().round() + more) / (turned.round() + more) * (turned.backed() ? -1 : 1);
    }

    /** The line its middle runs along. */
    public Serpentine line() {
        return new Serpentine(all().stream().map(t -> new Serpentine.Wheel(t.at(), t.round() + THICK / 2 + 0.02,
                t.backed())).toList());
    }
}
