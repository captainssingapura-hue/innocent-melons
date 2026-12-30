package melons.innocent.core.flying;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;

/**
 * How much is done for whoever flies an aircraft: one way for going over the ground, one for up and down and one for
 * turning about, any with any. They make what is asked into how it is to go; none knows what asks, nor what moves the
 * aircraft. Told to the engine, it flies so from then on.
 *
 * @param ground over the ground
 * @param up     up and down
 * @param round  turning about
 */
public record Helped(OverGround ground, UpAndDown up, RoundAbout round) implements Event<Machine> {

    /** As much as can be, for whoever has only keys: it goes as fast as it is told, and let go it stays as it is. */
    public Helped() {
        this(new GroundSpeed(), new ClimbSpeed(), new TurnSpeed());
    }

    /** What is kept in mind {@code seconds} on. */
    Kept keeps(final Moment now, final Asked asked, final double seconds) {
        final Moment over = with(now, ground.keeps(now, asked, seconds));
        return round.keeps(with(over, up.keeps(over, asked)), asked);
    }

    /** What is kept in mind where it stands: which way it points, for when it rolls along. */
    Kept stands(final Moment now, final Asked asked) {
        return new Kept().heading(round.keeps(now, asked).heading());
    }

    private Moment with(final Moment now, final Kept kept) {
        return new Moment(now.craft(), now.moves(), kept, now.high(), now.pull(), now.borne());
    }
}
