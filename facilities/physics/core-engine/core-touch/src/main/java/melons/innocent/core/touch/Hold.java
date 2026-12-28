package melons.innocent.core.touch;

/**
 * What comes of two things touching.
 *
 * @param grip    the most the two hold, as a share of what the same thing holds on dry asphalt: so whatever has a grip
 *                of its own, found by trying it there, keeps it
 * @param slip    how much a tyre slips when it holds the most, as a share of how fast it goes
 * @param left    how much of that hold is left once it slides, as a share of it
 * @param fades   how much less each newton holds under twice the load it is meant for, as a share
 * @param rolling what resists rolling, as a share of the load
 * @param sinks   how deep it sinks, in centimetres for each newton that presses on a square centimetre
 */
public record Hold(double grip, double slip, double left, double fades, double rolling, double sinks) {

    public Hold {
        if (!(grip > 0 && slip > 0 && left > 0 && left <= 1 && fades >= 0 && rolling >= 0 && sinks >= 0)) {
            throw new IllegalArgumentException("two things that touch hold somewhat, and nothing helps them: " + grip
                    + ", " + slip + ", " + left + ", " + fades + ", " + rolling + ", " + sinks);
        }
    }
}
