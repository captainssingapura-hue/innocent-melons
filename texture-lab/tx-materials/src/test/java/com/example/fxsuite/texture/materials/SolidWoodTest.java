package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.form.Cut;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Term;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Wood is one function of a place in a log, and the looks of timber come of how a board is cut from it: close stripes
 * across a face sawn across the rings, wide arches on one sawn along them, hardly any change along the grain, and
 * rings both ways on an end.
 */
class SolidWoodTest {

    private static final double FINE = 0.002;

    private Reckoning late(final long tree) {
        final Term term = new SolidWood(new Oak().species(), new Felled(tree)).surface().terms().stream()
                .filter(one -> one.name().equals("late wood")).findFirst().orElseThrow();
        return new Reckoning(term.shown().node());
    }

    /** How many times the late wood comes and goes along a line of a board, 16 cm of it, by its three ways. */
    private int rings(final Reckoning late, final Cut cut, final double length, final double width,
                      final double thick) {
        int changes = 0;
        boolean dark = false;
        for (int step = 0; step <= 1600; step++) {
            final double far = (step - 800) * 0.01;
            final Vec3 at = cut.in(far * length, far * width, far * thick);
            final boolean now = late.at(new Seen().sample(at, FINE))[0] > 0.3;
            changes += step > 0 && now != dark ? 1 : 0;
            dark = now;
        }
        return changes;
    }

    @Test
    void theThreeLooksOfTimberComeOfTheThreeWaysOfCuttingIt() {
        final Reckoning late = late(1);
        final Cut quarter = new Cut(500, 22, 90);
        final Cut plain = new Cut(500, 22, 0);
        final int across = rings(late, quarter, 0, 1, 0);
        final int arched = rings(late, plain, 0, 1, 0);
        assertTrue(across > 60, "sawn across the rings a face has a stripe to each year: " + across);
        assertTrue(arched < across / 3, "sawn along them it has a few wide arches: " + arched);
        assertTrue(rings(late, quarter, 1, 0, 0) < 10, "and along the grain hardly anything changes: "
                + rings(late, quarter, 1, 0, 0));
        final Cut heart = new Cut(500, 0, 0);
        assertTrue(rings(late, heart, 0, 1, 0) > 40 && rings(late, heart, 0, 0, 1) > 40,
                "an end with the pith in it has rings both ways");
    }

    @Test
    void theSameDescriptionIsTheSameWoodAndAnotherTreeIsOtherWood() {
        final Vec3 at = new Cut(120, 17, 30).in(3, 2, 0.5);
        int differs = 0;
        for (int step = 0; step < 200; step++) {
            final Vec3 there = at.plus(new Vec3(0, step * 0.05, 0));
            assertEquals(late(4).at(new Seen().sample(there, FINE))[0], late(4).at(new Seen().sample(there, FINE))[0]);
            differs += late(4).at(new Seen().sample(there, FINE))[0] != late(5).at(new Seen().sample(there, FINE))[0]
                    ? 1 : 0;
        }
        assertTrue(differs > 50, "two trees of one species differ: " + differs);
        assertNotEquals(new Felled(4), new Felled(5));
    }

    @Test
    void farOffEveryFeatureHasComeToItsAverageSoNothingShimmers() {
        final Reckoning late = late(1);
        double least = 1;
        double most = 0;
        for (int step = 0; step < 400; step++) {
            final double shown = late.at(new Seen().sample(new Cut(500, 22, 90).in(0, step * 0.037, 0), 30))[0];
            least = Math.min(least, shown);
            most = Math.max(most, shown);
        }
        assertTrue(most - least < 0.08, "a pixel covering thirty centimetres sees one even share: " + least
                + " to " + most);
    }
}
