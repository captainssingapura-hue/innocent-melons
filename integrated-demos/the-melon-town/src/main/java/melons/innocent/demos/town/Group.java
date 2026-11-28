package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.flight.Barred;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The figures flying with the one that is flown: so many of them, in ranks of five behind it, a metre and a half
 * apart and two metres rank from rank. Each makes for its own place in the ranks as the lead moves and turns, a
 * little at a time, and each is kept out of what bars the lead, by itself: so one whose way is barred is left
 * behind and comes on when its way is clear. How many there are may be changed while they fly.
 *
 * <p>They are moved once for each picture, not once for each step of the flight, so how they go is not kept in a
 * kept run.
 */
final class Group {

    /** How the ranks are spaced, in centimetres, and how many stand in one. */
    private static final double BESIDE = 150;
    private static final double BEHIND = 200;
    private static final int RANK = 5;

    /** How far a follower goes at a time, and at most for one picture, in centimetres. */
    private static final double PACE = 50;
    private static final double MOST = 400;

    private final Barred barred;
    private final List<Vec3> followers = new ArrayList<>();
    private int wanted;
    private double yaw;
    /** How big every figure is, of its full size. */
    private double scale = 1;

    /** A group of {@code size} in all, the lead counted, kept out by {@code barred}. */
    Group(final Barred barred, final int size) {
        this.barred = barred;
        this.wanted = Math.max(0, size - 1);
    }

    /** From now on {@code size} in all, the lead counted. */
    void sized(final int size) {
        wanted = Math.max(0, size - 1);
    }

    /** From now on every figure {@code share} of its full size. */
    void scaled(final double share) {
        scale = share;
    }

    /** How big every figure is, of its full size. */
    double scale() {
        return scale;
    }

    /** How many there are in all, the lead counted. */
    int size() {
        return wanted + 1;
    }

    /** The lead's feet now at {@code lead} and it turned {@code round} degrees: every follower makes for its place. */
    void led(final Vec3 lead, final double round) {
        yaw = round;
        while (followers.size() > wanted) {
            followers.remove(followers.size() - 1);
        }
        for (int follower = 0; follower < wanted; follower++) {
            final Vec3 place = place(lead, round, follower);
            if (follower >= followers.size()) {
                followers.add(place);
            } else {
                followers.set(follower, toward(followers.get(follower), place));
            }
        }
    }

    /** Where each follower's feet are. */
    List<Vec3> followers() {
        return List.copyOf(followers);
    }

    /** How far round the group is turned, in degrees: the lead's. */
    double yaw() {
        return yaw;
    }

    /** A follower's place in the ranks behind a lead at {@code lead}, turned {@code round} degrees. */
    private Vec3 place(final Vec3 lead, final double round, final int follower) {
        final double turned = Math.toRadians(round);
        final Vec3 ahead = new Vec3(Math.sin(turned), 0, Math.cos(turned));
        final Vec3 right = new Vec3(Math.cos(turned), 0, -Math.sin(turned));
        final double beside = (follower % RANK - RANK / 2) * BESIDE;
        final double behind = (follower / RANK + 1) * BEHIND;
        return lead.plus(right.times(beside)).minus(ahead.times(behind));
    }

    /** From {@code from} toward {@code place}, a pace at a time, each pace only as far as it is not barred. */
    private Vec3 toward(final Vec3 from, final Vec3 place) {
        Vec3 at = from;
        double left = Math.min(MOST, place.minus(from).length());
        while (left > 0) {
            final Vec3 way = place.minus(at);
            final double far = way.length();
            if (far < 1e-6) {
                break;
            }
            final double pace = Math.min(Math.min(PACE, left), far);
            at = barred.allowed(at, at.plus(way.times(pace / far)));
            left -= pace;
        }
        return at;
    }
}
