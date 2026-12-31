package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

/**
 * A rotor that no engine turns in the air, but the air itself, coming up through it as it is taken along leaning back:
 * a gyroplane's. Whoever flies it leans it, any way. In radians, and those a second.
 *
 * @param fan     it, facing straight up
 * @param leans   how far back it leans, the stick let go
 * @param tilts   how much further the stick all the way over leans it, whichever way
 * @param readied how fast an engine turns it before it is let roll
 */
public record Blown(Fan fan, double leans, double tilts, double readied) {

    public Blown {
        if (!(leans > 0 && tilts > 0 && leans + tilts < Math.PI / 4 && readied > 0)) {
            throw new IllegalArgumentException("it leans back a little: " + leans + ", " + tilts + ", " + readied);
        }
    }

    /** How it is turned from standing straight up, the stick so far back and to the right, of all the way. */
    public Turn leant(final double back, final double right) {
        final Spot about = new Spot(-leans - tilts * back, 0, -tilts * right);
        return about.length() > 0 ? new Turn(about, about.length()) : new Turn();
    }
}
