package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Astride, the bot has its hands on the grips and its soles on the pegs, leant as far as whoever rides upright leans. */
class AstrideTest {

    private final Bot bot = new Bot();

    private Vec3 middle(final Limb limb, final boolean last, final Astride how) {
        final List<Courier.Piece> pieces = bot.pieces();
        Vec3 at = null;
        for (int part = 0; part < pieces.size(); part++) {
            if (pieces.get(part).limb() == limb && (at == null || last)) {
                final Courier.Placed placed = bot.astride(how).get(part);
                at = new Vec3(placed.stands().at(0, 3), placed.stands().at(1, 3), placed.stands().at(2, 3));
            }
        }
        return at;
    }

    @Test
    void itsHandsAreOnTheGripsAndItsSolesOnThePegs() {
        for (final double lean : new double[] {0, 12, 24}) {
            final Astride how = new Astride(lean, new Vec3(32, 24, 52), new Vec3(18, -45, 12), 12);
            final Vec3 right = middle(Limb.RIGHT_FOREARM, true, how);
            assertTrue(right.minus(how.grip()).length() < 2, lean + " leant, its palm at " + right);
            final Vec3 left = middle(Limb.LEFT_FOREARM, true, how);
            assertEquals(-right.x(), left.x(), 0.5);
            // its foot's middle is 3.5 over its sole and 6 ahead of its ankle
            final Vec3 foot = middle(Limb.RIGHT_FOOT, true, how);
            assertEquals(-45 + 3.5, foot.y(), 3, lean + " leant, its foot at " + foot);
            assertEquals(12 + 6, foot.z(), 3);
        }
    }
}
