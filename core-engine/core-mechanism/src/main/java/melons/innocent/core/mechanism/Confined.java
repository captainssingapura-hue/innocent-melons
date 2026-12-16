package melons.innocent.core.mechanism;

/**
 * The engine for a body that can only go to and fro in a room: a flight with one way to go. It knows the body's size
 * and weight, what drives it, how long the room is and how much of the way is upward, and from those how quickly it can
 * gather speed and lose it just now, with whatever weight is in it; so a car with nothing hung against it starts up
 * more slowly the more there is in it, and one that is too heavy stays where it is. Told where to go, it goes there and
 * stops. Told the same it does the same.
 *
 * @param body  what goes
 * @param drive what drives it
 * @param room  how long the room is, the way it goes, in centimetres
 * @param rises how much of its way is upward: one, straight up; nothing, on the level
 */
public record Confined(Carriage body, Drive drive, double room, double rises) {

    /** How hard the world pulls, in centimetres a second each second. */
    private static final double PULL = 981;
    /** So many centimetres to a metre, newtons being of metres. */
    private static final double METRE = 100;
    /** How near where it is to be counts as there, in centimetres. */
    private static final double THERE = 0.02;
    /** How much of the slowing it could do it plans on, so that it comes to its stop nearly still. */
    private static final double EASY = 0.7;

    public Confined {
        if (!(room >= body.length()) || !(Math.abs(rises) <= 1)) {
            throw new IllegalArgumentException("a room of " + room + " for a body of " + body.length());
        }
    }

    /** How far it can go in all: the room there is besides itself. */
    public double most() {
        return room - body.length();
    }

    /**
     * How quickly it can be made to go faster onward, {@code load} in it; or back, where {@code way} is less than 0.
     */
    private double gathers(final double way, final double load) {
        final double moved = body.mass() + body.counter() + load;
        final double pulled = PULL * rises * (body.mass() + load - body.counter()) / moved;
        return Math.min(drive.gathers(), METRE * drive.push() / moved - way * pulled);
    }

    /** Whether it can be moved at all, up or along, with so many kilograms in it. */
    public boolean carries(final double load) {
        return gathers(1, load) > 0 && gathers(-1, load) > 0;
    }

    /**
     * How it goes a tick of so many {@code seconds} on from {@code now}, to go to {@code wanted} along its way with so
     * many kilograms in it, and {@code held} where something is in its way.
     */
    public Along stepped(final Along now, final double wanted, final double load, final boolean held,
                         final double seconds) {
        if (held || !carries(load)) {
            return new Along(now.far(), 0);
        }
        final double to = Math.clamp(wanted, 0, most());
        final double left = to - now.far();
        final double way = Math.signum(left);
        if (Math.abs(left) <= THERE && Math.abs(now.going()) <= drive.gathers() * seconds) {
            return new Along(to, 0);
        }
        // as fast as it may go and still stop where it is wanted, slowing a little more gently than it could
        final double aimed = way * Math.min(drive.fastest(),
                Math.sqrt(2 * EASY * gathers(-way, load) * Math.abs(left)));
        final double going = now.going() + Math.clamp(aimed - now.going(), -gathers(-1, load) * seconds,
                gathers(1, load) * seconds);
        final double far = now.far() + going * seconds;
        if (far <= 0 || far >= most()) {
            return new Along(Math.clamp(far, 0, most()), 0);
        }
        return (to - far) * left <= 0 ? new Along(to, 0) : new Along(far, going);
    }
}
