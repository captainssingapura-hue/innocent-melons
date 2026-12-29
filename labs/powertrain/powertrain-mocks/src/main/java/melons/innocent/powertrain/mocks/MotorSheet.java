package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

import java.util.List;

/**
 * An engine's sheet: all that is said of one that stands in for an engine not made yet. How it runs and what it sounds
 * like are worked out from this, and so is about how large it is.
 *
 * @param title     what it is called
 * @param laid      how its cylinders are laid out
 * @param cylinders how many it has
 * @param litres    how much they sweep
 * @param diesel    whether it burns diesel, and not petrol
 * @param blown     whether a turbocharger blows it
 * @param pulls     how hard it pulls with its throttle wide open, by how fast it turns, the slowest first
 * @param idle      how fast it idles, in turns a minute
 * @param limit     how fast its limiter lets it turn
 * @param heavy     how hard it is to speed up, in kilogram square metres
 * @param mass      how heavy it is, in kilograms, with all that is fast to it
 * @param out       how long its exhaust is, to the open air, in centimetres
 */
public record MotorSheet(String title, Laid laid, int cylinders, double litres, boolean diesel, boolean blown,
                         List<Pulling.At> pulls, double idle, double limit, double heavy, double mass, double out) {

    /** What it takes to turn over, in newton metres for each litre, and how much more for each turn a minute. */
    private static final double DRAGS = 7;
    private static final double PETROL = 0.002;
    private static final double DIESEL = 0.0047;
    private static final double WATTS = 2 * Math.PI / 60;
    /** How much further apart than its bore is wide its cylinders are. */
    private static final double APART = 1.15;

    public MotorSheet {
        pulls = List.copyOf(pulls);
        if (!(cylinders > 0 && litres > 0 && mass > 0 && out > 0) || laid != Laid.IN_LINE && cylinders % 2 != 0) {
            throw new IllegalArgumentException(title + ": some cylinders, as many in either bank");
        }
    }

    /** It as what it drives knows it. */
    public Motor motor() {
        return new Motor(title, new Pulling(pulls), idle, limit, DRAGS * litres, (diesel ? DIESEL : PETROL) * litres,
                heavy);
    }

    /** How it runs, and what it sounds like. */
    public EngineRuns<?> runs() {
        return blown ? new BlownRunning(this) : new FreeRunning(this);
    }

    /** The most power it has anywhere, in watts. */
    public double watts() {
        final Pulling pulling = new Pulling(pulls);
        double most = 0;
        for (double revs = idle; revs <= limit; revs += 10) {
            most = Math.max(most, pulling.pull(revs) * revs * WATTS);
        }
        return most;
    }

    /** How many cylinders are one behind another in it. */
    public int along() {
        return laid == Laid.IN_LINE ? cylinders : cylinders / 2;
    }

    /** How wide each cylinder's bore is, as wide as its piston goes far, in centimetres. */
    public double bore() {
        return Math.cbrt(4 / Math.PI * litres * 1_000 / cylinders);
    }

    /** How far apart its cylinders are, one behind another, in centimetres. */
    public double spacing() {
        return APART * bore();
    }
}
