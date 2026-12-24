package melons.innocent.extended.corner;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Map;

/**
 * The points a corner's wheel end is made to, on the right, in the platform's frame, front or rear alike: the wheel's
 * middle; where the hub turns in the carrier, where the brake's disc sits on it and where the wheel is bolted to it;
 * where the caliper is bolted to the carrier; and where each link meets the carrier, by name.
 */
public interface WheelEnd {

    /** What the corner's parts are called before what they are: nothing at the rear, "front " at the front. */
    String called();

    /** The wheel's middle. */
    Vec3 wheel();

    /** Where the hub turns in the carrier. */
    Vec3 hub();

    /** Where the brake's disc sits on the hub. */
    Vec3 disc();

    /** Where the wheel is bolted to the hub. */
    Vec3 hubFace();

    /** Where the caliper is bolted to the carrier. */
    Vec3 caliper();

    /** Where each link meets the carrier, by the name the carrier calls it. */
    Map<String, Vec3> carried();

    /**
     * The way each link's joint at the carrier points, by the same names: up or down, a ball pin's stud drawn into a
     * boss; level, a bush's bolt through a fork.
     */
    Map<String, Vec3> axes();

    /** Whether the carrier is forged, slim; or cast, stouter. */
    boolean forged();

    /** Whether a half shaft is drawn going through its carrier to its hub. */
    default boolean driven() {
        return false;
    }

    /** How far round the hole in its carrier that shaft goes through is. */
    default double through() {
        return 3.2;
    }

    /** How far round the carrier's ring is, which the hub turns in. */
    default double ring() {
        return 7.5;
    }

    /** How much shorter that ring is, inboard, than a wheel's bearing alone lets it be. */
    default double cut() {
        return 0;
    }

    /** How far out from the hub's middle its arms begin, in that ring. */
    default double root() {
        return ring() * 0.6;
    }

    /** How far outboard of its ring its arm to the {@code link} bows, round what is inside it; nought, straight. */
    default double bowed(final String link) {
        return 0;
    }

    /** How far over a ball joint the middle of its boss on the carrier is. */
    default double pinned() {
        return 3.4;
    }
}
