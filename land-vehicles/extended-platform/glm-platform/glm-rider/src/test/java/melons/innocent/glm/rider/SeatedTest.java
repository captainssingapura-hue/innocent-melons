package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.V3;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A figure astride the motorcycle. The male model, 188 cm, sat with its hands on the grips and the balls of its feet
 * on the pegs, within a centimetre and a half; its knees bent and its hips forward as a rider's are, alike either
 * side; every joint within how far it turns. Its bars turned, its hands going with the grips. A figure 160 cm tall,
 * its arms shorter, leaning further forward to reach the same bars. In boots, its feet resting on the pegs through
 * their soles, its knees bent further. Its feet near level as long as it reaches: the smaller figure's are; the
 * model's, its legs too long for this bike's pegs, cannot be, and it rides on its toes.
 */
class SeatedTest {

    private static final double WITHIN = 1.5;

    private final BikeRidden bike = new BikeRidden();
    private final Seated seated = new Seated();

    @Test
    void theModelSitsItsHandsOnTheGripsItsFeetOnThePegsAlikeEitherSide() {
        final Places straight = bike.places(0);
        final Sitting sat = seated.sat(new Seating(straight.seat(), 188), straight);
        assertTrue(sat.worst() < WITHIN, "every reach made: " + sat.misses());
        final Pose p = sat.pose();
        for (final Part thigh : new Part[] {Part.RIGHT_THIGH, Part.LEFT_THIGH}) {
            final double hip = p.get(thigh, Dof.HIP_FORWARD);
            assertTrue(hip > 45 && hip < 110, "the hip forward as a rider's: " + hip);
        }
        final double right = p.get(Part.RIGHT_SHIN, Dof.KNEE);
        assertTrue(right > 60 && right < Dof.KNEE.max(), "the knee bent: " + right);
        assertEquals(right, p.get(Part.LEFT_SHIN, Dof.KNEE), 3, "alike either side");
        for (final Part part : Part.values()) {
            for (final Dof dof : part.dofs()) {
                final double v = p.get(part, dof);
                assertTrue(v >= dof.min() - 1e-9 && v <= dof.max() + 1e-9, part + " " + dof + " " + v);
            }
        }
        System.out.printf(Locale.ROOT, "misses %s; hip %.0f, knee %.0f, spine %.0f + %.0f, tilt %.0f%n",
                sat.misses(), p.get(Part.RIGHT_THIGH, Dof.HIP_FORWARD), right,
                p.get(Part.ABDOMEN, Dof.SPINE_BEND), p.get(Part.CHEST, Dof.SPINE_BEND), p.get(Part.PELVIS, Dof.TILT));
    }

    @Test
    void itsHandsGoWithTheBarsAndAShorterFigureLeansFurtherToReachThem() {
        final Places turned = bike.places(bike.lock() * 0.6);
        final Sitting steering = seated.sat(new Seating(turned.seat(), 188), turned);
        assertTrue(steering.worst() < WITHIN, "the bars turned, every reach made: " + steering.misses());
        final Places straight = bike.places(0);
        final Sitting model = seated.sat(new Seating(straight.seat(), 188), straight);
        final Sitting smaller = seated.sat(new Seating(straight.seat(), 160), straight);
        assertTrue(smaller.worst() < WITHIN, "a smaller figure reaching too: " + smaller.misses());
        assertTrue(lean(smaller.pose()) > lean(model.pose()), lean(smaller.pose()) + " against " + lean(model.pose()));
    }

    @Test
    void inBootsItsFeetRestOnThePegsThroughTheirSolesItsKneesBentFurther() {
        final Places straight = bike.places(0);
        final Seating seating = new Seating(straight.seat(), 188);
        final Sitting bare = seated.sat(seating, straight);
        final Sitting booted = seated.sat(seating, straight, 2);
        assertTrue(booted.worst() < WITHIN, "in boots, every reach made: " + booted.misses());
        assertTrue(booted.pose().get(Part.RIGHT_SHIN, Dof.KNEE) > bare.pose().get(Part.RIGHT_SHIN, Dof.KNEE),
                "its knees bent further, its feet the soles' depth higher");
    }

    @Test
    void aSmallerFigureKeepsItsFeetNearLevelTheTallestCannotAndRidesOnItsToes() {
        final Places straight = bike.places(0);
        final Sitting smaller = seated.sat(new Seating(straight.seat(), 160), straight, 2);
        final Sitting model = seated.sat(new Seating(straight.seat(), 188), straight, 2);
        assertTrue(smaller.worst() < WITHIN && model.worst() < WITHIN, smaller.misses() + ", " + model.misses());
        assertTrue(Math.abs(pitch(smaller)) < 5, "the smaller figure's foot near level: " + pitch(smaller));
        assertTrue(pitch(model) < pitch(smaller) - 3, "the model's on its toes: " + pitch(model));
    }

    /** How far the ball of {@code sat}'s right foot is above its heel, cm, in its own frame. */
    private double pitch(final Sitting sat) {
        final V3 heel = sat.rig().place(Part.RIGHT_FOOT, new V3(0, -6.5, -3));
        final V3 ball = sat.rig().place(Part.RIGHT_FOOT, new V3(0, -6.5, 11.5));
        return ball.y() - heel.y();
    }

    /** How far forward {@code p} leans its trunk: its pelvis tipped and its spine bent. */
    private double lean(final Pose p) {
        return p.get(Part.PELVIS, Dof.TILT) + p.get(Part.ABDOMEN, Dof.SPINE_BEND) + p.get(Part.CHEST, Dof.SPINE_BEND);
    }
}
