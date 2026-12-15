package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * Flying by leaning: the engine for what four propellers hold up, all of them pushing along the way up through its
 * back. How it is wanted to go says how it is wanted to speed up; that and the place's pull say what push is wanted,
 * and so which way it is to lean; it turns toward that lean as fast as it can, and the push as it truly leans is what
 * speeds it up. There is no air: at a steady speed it flies level. Where a place pulls at nothing it can go nowhere
 * aside, having nothing to lean against.
 *
 * <p>What is in the way stops it the ways it is in the way and no other, and it neither turns nor leans into a thing.
 *
 * @param rotors what room it takes
 */
public record Quadcopter(Rotors rotors) {

    /** How far it leans at most, and how fast, in degrees and degrees a second. */
    private static final double STEEPEST = 35;
    private static final double LEANS = 120;
    /** In how long it would come to the way it is wanted to go over the ground, and up or down, in seconds. */
    private static final double EASES = 0.4;
    private static final double LIFTS = 0.25;
    /** How hard its propellers push at most, of what holds it up. */
    private static final double MOST = 2.5;
    /** How far it puts itself off what it would swing into in a tick, by how much at a time, in centimetres. */
    private static final double OFF = 0.5;
    private static final double MOST_OFF = 2;

    /**
     * {@code now} a tick later.
     *
     * @param wanted  how it is wanted to go, every way, in centimetres a second
     * @param turn    by how many degrees it is turned
     * @param room    what there is round it
     * @param pull    how hard the place pulls, in centimetres a second each second
     * @param seconds how long the tick is
     */
    public Hovering flown(final Hovering now, final Spot wanted, final double turn, final Room room,
                          final double pull, final double seconds) {
        final double rises = Math.clamp((wanted.up() - now.going().up()) / LIFTS, -pull / 2, (MOST - 1) * pull);
        final Spot level = new Spot(wanted.across() - now.going().across(), 0, wanted.along() - now.going().along())
                .times(1 / EASES);
        final double lift = pull + rises;
        final double most = lift * Math.tan(Math.toRadians(STEEPEST));
        final Spot held = level.length() > most ? level.unit().times(most) : level;
        final Hovering leaning = turned(now, lift > 0 ? held.plus(new Spot(0, lift, 0)).unit() : now.up(), turn, room,
                seconds);
        // it pushes as hard as keeps its height, or changes it as wanted, leaning as it does
        final Spot pushed = leaning.up().times(lift / leaning.up().up()).minus(new Spot(0, pull, 0));
        return gone(leaning, now.going().plus(pushed.times(seconds)), room, seconds);
    }

    /** Turned, and leaning toward {@code up} as far as a tick takes it, wherever there is room to. */
    private Hovering turned(final Hovering now, final Spot up, final double turn, final Room room,
                            final double seconds) {
        final Hovering round = new Hovering(now.feet(), now.yaw() + turn, now.going(), now.up());
        final Hovering turned = turn == 0 ? round : come(round, now, room);
        final double off = Math.toDegrees(Math.acos(Math.clamp(now.up().dot(up), -1, 1)));
        final double share = off <= LEANS * seconds ? 1 : LEANS * seconds / off;
        final Hovering leant = new Hovering(turned.feet(), turned.yaw(), turned.going(),
                turned.up().plus(up.minus(turned.up()).times(share)).unit());
        return come(leant, turned, room);
    }

    /**
     * It come to be as {@code next} from as it is {@code now}: where it is, if there is room or there was none before;
     * else put off a little from what its far side would swing into, if there is room there; else as it was.
     */
    private Hovering come(final Hovering next, final Hovering now, final Room room) {
        if (rotors.fit(room, next) || !rotors.fit(room, now)) {
            return next;
        }
        for (double far = OFF; far <= MOST_OFF; far += OFF) {
            for (final Spot way : List.of(new Spot(1, 0, 0), new Spot(-1, 0, 0), new Spot(0, 0, 1),
                    new Spot(0, 0, -1), new Spot(0, 1, 0), new Spot(0, -1, 0))) {
                final Hovering off = moved(next, way.times(far));
                if (rotors.fit(room, off)) {
                    return off;
                }
            }
        }
        return now;
    }

    /** Moved by the mean of how it went and how it goes, one way at a time, and stopped each way it is barred. */
    private Hovering gone(final Hovering now, final Spot pushed, final Room room, final double seconds) {
        final Spot far = now.going().plus(pushed).times(seconds / 2);
        Hovering at = now;
        Spot going = pushed;
        // up first: it rises off what it stands among before it goes aside
        final Hovering up = moved(at, new Spot(0, far.up(), 0));
        if (far.up() > 0 && !rotors.fit(room, at) || rotors.fit(room, up)) {
            at = up;
        } else {
            going = new Spot(going.across(), 0, going.along());
        }
        final Hovering across = moved(at, new Spot(far.across(), 0, 0));
        if (rotors.fit(room, across)) {
            at = across;
        } else {
            going = new Spot(0, going.up(), going.along());
        }
        final Hovering along = moved(at, new Spot(0, 0, far.along()));
        if (rotors.fit(room, along)) {
            at = along;
        } else {
            going = new Spot(going.across(), going.up(), 0);
        }
        return new Hovering(at.feet(), at.yaw(), going, at.up());
    }

    private Hovering moved(final Hovering now, final Spot by) {
        return new Hovering(now.feet().plus(by), now.yaw(), now.going(), now.up());
    }
}
