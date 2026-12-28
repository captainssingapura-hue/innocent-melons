package melons.innocent.core.collision;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * How a thing goes, over the ground: how fast and which way, and how fast it turns; and what a touch does to that, by
 * one push where the two touch, square out of the solid, as hard as takes away all its going into it, and along the
 * solid as hard as the two rub at the most. The solid stands still and is not moved, so how heavy the thing is does not
 * matter. It neither bounces nor crumples yet.
 *
 * @param goes    how fast it goes, and which way, in centimetres a second
 * @param turning how fast it turns about the upright, in radians a second, to the right as it is more
 */
record Struck(Spot goes, double turning) {

    /** How hard the two rub along each other, of how hard they are pushed together: painted metal on a wall. */
    private static final double RUBS = 0.3;
    private static final double STILL = 1e-9;

    /** How it goes after {@code contact}, its {@code body}'s middle being at {@code middle} in the world. */
    Struck by(final Contact contact, final Body body, final Spot middle) {
        final Spot out = flat(contact.out());
        if (out.length() < STILL) {
            return this;
        }
        final Spot square = out.unit();
        final Spot arm = flat(contact.spot().minus(middle));
        final double turns = turns(body);
        final double into = -at(arm).dot(square);
        if (into <= 0) {
            return this;
        }
        final double push = into / gives(arm, square, turns);
        final Struck stopped = pushed(square.times(push), arm, turns);
        final Spot slides = stopped.at(arm);
        final Spot along = slides.minus(square.times(slides.dot(square)));
        if (along.length() < STILL) {
            return stopped;
        }
        final Spot against = along.unit().times(-1);
        return stopped.pushed(against.times(Math.min(RUBS * push, along.length() / gives(arm, against, turns))), arm,
                turns);
    }

    /** How fast the spot of it that is so far from its middle goes over the ground. */
    private Spot at(final Spot arm) {
        return flat(goes).plus(new Spot(0, turning, 0).cross(arm));
    }

    /** How it goes once pushed so, a push being for each unit of its weight. */
    private Struck pushed(final Spot push, final Spot arm, final double turns) {
        return new Struck(goes.plus(push), turning + arm.cross(push).up() / turns);
    }

    /** How much faster the spot at {@code arm} goes {@code toward} for a unit of push there that way. */
    private double gives(final Spot arm, final Spot toward, final double turns) {
        final double lever = arm.cross(toward).up();
        return 1 + lever * lever / turns;
    }

    /** How hard it is to turn about the upright, for each unit of its weight: as a box filled evenly. */
    private double turns(final Body body) {
        final Bounds round = body.round();
        final Spot span = round.most().minus(round.least());
        return (span.across() * span.across() + span.along() * span.along()) / 12;
    }

    private Spot flat(final Spot way) {
        return new Spot(way.across(), 0, way.along());
    }
}
