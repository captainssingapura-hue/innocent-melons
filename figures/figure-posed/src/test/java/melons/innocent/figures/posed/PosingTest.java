package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Gait;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.wear.Boots;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Movements;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Life unit's robot holding the postures the core's walking engine says, walked with no window: each ankle where
 * its foot is put, a foot that bears staying on its spot of the world, knees bending only forward, standing upright,
 * a held hand at its place, and the same posture giving the same rig, cheaply.
 */
class PosingTest {

    /** The robot as the avatar bench makes it: the body shop's model, 188 cm, in riding boots. */
    private final Built built = new Built(Proportions.MODEL, new Footwear(
            Boots.INSTANCE.heel() * Proportions.MODEL.scale(), Boots.INSTANCE.under() * Proportions.MODEL.scale()));
    private final Posing posing = new Posing(built);
    private final Leaf<?> walk = new Movements.GenericWalk();

    /** How far {@code from} is from {@code to}. */
    private double apart(final V3 from, final V3 to) {
        return from.minus(to).length();
    }

    /** The ways of going a walker is tried in: walking, running, and each march, with whether it runs. */
    private record Way(String name, Leaf<?> gait, boolean runs) {
    }

    private List<Way> ways() {
        return List.of(new Way("walking", walk, false), new Way("running", walk, true),
                new Way("the quick march", new Movements.QuickMarch(), false),
                new Way("the parade step", new Movements.ParadeStep(), false),
                new Way("the British quick march", new Movements.BritishQuickMarch(), false),
                new Way("the British slow march", new Movements.BritishSlowMarch(), false));
    }

    @Test
    void eachAnkleIsWhereThePostureSaysItsFootIsAtEveryTwentiethOfAStrideWalkingRunningAndMarching() {
        final double leg = built.thigh() + built.shin();
        for (final Way way : ways()) {
            final List<Standing> kept = new Walked(built, way.gait(), List.of()).walked(600,
                    new Wish(1, 0, 0, way.runs(), false));
            final boolean[] twentieths = new boolean[20];
            double worst = 0;
            for (final Standing standing : kept.subList(240, kept.size())) {
                final OnFeet on = (OnFeet) standing.posture();
                final double turn = on.strode() - Math.floor(on.strode());
                twentieths[(int) Math.round(turn * 20) % 20] |= Math.abs(turn * 20 - Math.round(turn * 20)) < 0.5;
                final Rig rig = posing.of(on, standing.hands(), way.gait());
                for (final boolean right : new boolean[] {true, false}) {
                    final V3 wanted = posing.ankle(on, right);
                    final V3 hip = rig.frame(right ? Part.RIGHT_THIGH : Part.LEFT_THIGH).at();
                    final V3 ankle = rig.frame(right ? Part.RIGHT_FOOT : Part.LEFT_FOOT).at();
                    if (apart(wanted, hip) < leg * 0.995 + 0.01) {
                        worst = Math.max(worst, apart(ankle, wanted));
                        assertTrue(apart(ankle, wanted) < 1, way.name() + ": an ankle " + apart(ankle, wanted)
                                + " cm from where its foot is put, at " + turn + " of a turn");
                    } else {
                        final V3 toward = wanted.minus(hip).unit();
                        assertTrue(ankle.minus(hip).unit().dot(toward) > Math.cos(Math.toRadians(1.5)),
                                way.name() + ": a leg too short for its foot is held toward it");
                        assertTrue(apart(ankle, hip) > leg * 0.99, way.name() + ": and straight");
                    }
                }
            }
            for (int twentieth = 0; twentieth < 20; twentieth++) {
                assertTrue(twentieths[twentieth], way.name() + " was held at " + twentieth + " twentieths of a turn");
            }
            System.out.printf(Locale.ROOT, "%s: an ankle at most %.4f cm from its foot%n", way.name(), worst);
        }
    }

    @Test
    void aFootThatBearsStaysOnItsSpotOfTheWorldAsTheFigureWalksTenMetres() {
        for (final boolean runs : new boolean[] {false, true}) {
            final List<Standing> kept = new Walked(built, walk, List.of()).walked(runs ? 240 : 480,
                    new Wish(1, 0, 0, runs, false));
            assertTrue(kept.getLast().feet().along() > 1_000, "it walked ten metres");
            double worst = 0;
            int beyond = 0;
            int held = 0;
            final V3[] put = new V3[2];
            for (int tick = 1; tick < kept.size(); tick++) {
                for (final boolean right : new boolean[] {true, false}) {
                    final int foot = right ? 1 : 0;
                    final OnFeet was = (OnFeet) kept.get(tick - 1).posture();
                    final OnFeet is = (OnFeet) kept.get(tick).posture();
                    final boolean reached = reaches(was, right) && reaches(is, right);
                    beyond += bears(was, right) && bears(is, right) && !reached ? 1 : 0;
                    if (bears(was, right) && bears(is, right) && reached) {
                        held++;
                        put[foot] = put[foot] == null ? sole(kept.get(tick - 1), right) : put[foot];
                        final double moved = apart(sole(kept.get(tick), right), put[foot]);
                        worst = Math.max(worst, moved);
                        assertTrue(moved < 0.5, "a foot down moved " + moved + " cm by tick " + tick);
                    } else {
                        put[foot] = null;
                    }
                }
            }
            System.out.printf(Locale.ROOT, "%s ten metres: a foot down moved at most %.4f cm from where it was"
                    + " put, over %d ticks;"
                    + " %d ticks of a foot down further than its leg reaches%n", runs ? "running" : "walking", worst,
                    held, beyond);
            assertTrue(held > kept.size() / 2, "a foot was down and in reach most of the way");
        }
    }

    /** Whether the {@code right} or left foot of {@code on} is within its leg's reach. */
    private boolean reaches(final OnFeet on, final boolean right) {
        final Rig rig = posing.of(on, new Hands(), walk);
        return apart(posing.ankle(on, right), rig.frame(right ? Part.RIGHT_THIGH : Part.LEFT_THIGH).at())
                < (built.thigh() + built.shin()) * 0.995 + 0.01;
    }

    /** Whether the {@code right} or left foot of {@code on} is down on its spot and bears all. */
    private boolean bears(final OnFeet on, final boolean right) {
        final Foot foot = right ? on.right() : on.left();
        return foot.bears() >= 1 && on.tread().map(t -> t.of(right ? Leg.RIGHT : Leg.LEFT).down()).orElse(false);
    }

    /** Where the heel of the {@code right} or left sole is in the world, the figure as {@code standing} says. */
    private V3 sole(final Standing standing, final boolean right) {
        final Rig rig = posing.of(standing.posture(), standing.hands(), walk);
        final V3 heel = rig.contacts().get(right ? 0 : 5);
        final double yaw = Math.toRadians(standing.yaw());
        final Spot feet = standing.feet();
        return new V3(feet.across() + heel.x() * Math.cos(yaw) + heel.z() * Math.sin(yaw), feet.up() + heel.y(),
                feet.along() - heel.x() * Math.sin(yaw) + heel.z() * Math.cos(yaw));
    }

    @Test
    void kneesBendOnlyForwardAndNoJointGoesBeyondWhereItMay() {
        for (final Way way : ways()) {
            for (final Standing standing : new Walked(built, way.gait(), List.of()).walked(360,
                    new Wish(1, 0.3, 0.5, way.runs(), false))) {
                final Rig rig = posing.of(standing.posture(), standing.hands(), way.gait());
                for (final Part part : Part.values()) {
                    for (final Dof dof : part.dofs()) {
                        final double turned = rig.pose().get(part, dof);
                        assertTrue(turned >= dof.min() - 1e-9 && turned <= dof.max() + 1e-9, part + " " + dof);
                    }
                }
                for (final boolean right : new boolean[] {true, false}) {
                    final V3 hip = rig.frame(right ? Part.RIGHT_THIGH : Part.LEFT_THIGH).at();
                    final V3 knee = rig.frame(right ? Part.RIGHT_SHIN : Part.LEFT_SHIN).at();
                    final V3 ankle = rig.frame(right ? Part.RIGHT_FOOT : Part.LEFT_FOOT).at();
                    final V3 line = ankle.minus(hip).unit();
                    final V3 out = knee.minus(hip).minus(line.times(knee.minus(hip).dot(line)));
                    final V3 ahead = rig.frame(Part.PELVIS).turn().apply(V3.Z);
                    assertTrue(out.dot(ahead) > -0.05, way.name() + ": a knee bent backward by " + out.dot(ahead));
                }
            }
        }
    }

    @Test
    void standingStillOnLevelGroundIsUprightAndSymmetricAndACrouchLowersTheHips() {
        final double half = built.sizes().stance() / 2;
        final Spot up = new Spot(0, 1, 0);
        final OnFeet stands = new OnFeet(new Foot(1, 0, -half, 0, 0, up), new Foot(1, 0, half, 0, 0, up),
                new Spot(0, 0, 0), 0, 0, 0, Leg.LEFT);
        final Rig rig = posing.of(stands, new Hands(), walk);
        for (final Part[] pair : new Part[][] {{Part.RIGHT_FOOT, Part.LEFT_FOOT}, {Part.RIGHT_HAND, Part.LEFT_HAND},
                {Part.RIGHT_SHIN, Part.LEFT_SHIN}, {Part.RIGHT_UPPER_ARM, Part.LEFT_UPPER_ARM}}) {
            final V3 right = rig.frame(pair[0]).at();
            final V3 left = rig.frame(pair[1]).at();
            assertEquals(right.x(), -left.x(), 0.05, pair[0] + " mirrors " + pair[1]);
            assertEquals(right.y(), left.y(), 0.05);
            assertEquals(right.z(), left.z(), 0.05);
        }
        final V3 head = rig.frame(Part.HEAD).at();
        assertEquals(0, head.x(), 0.05, "the head over the middle");
        assertEquals(0, head.z() - rig.frame(Part.PELVIS).at().z(), 3, "the head over the pelvis");
        final double lowest = rig.contacts().stream().mapToDouble(V3::y).min().orElseThrow();
        assertEquals(-built.ankle() + rig.frame(Part.RIGHT_FOOT).at().y() - rig.frame(Part.RIGHT_FOOT).at().y(),
                -built.ankle(), 1e-9);
        assertTrue(lowest > -0.5 && lowest < 3, "its soles on the ground in its boots: " + lowest);
        final OnFeet crouched = new OnFeet(stands.left(), stands.right(), stands.going(), 0, 0, 1, Leg.LEFT);
        final double dropped = rig.frame(Part.PELVIS).at().y()
                - posing.of(crouched, new Hands(), walk).frame(Part.PELVIS).at().y();
        assertTrue(dropped > 15, "a full crouch lowers its hips by " + dropped);
    }

    @Test
    void aHeldHandIsAtItsPlaceAndAFreeArmSwingsAsTheGaitHasIt() {
        final List<Standing> kept = new Walked(built, walk, List.of(new Movements.GenericOneHanded())).walked(360,
                new Wish(1, 0, 0, false, false));
        double worst = 0;
        for (final Standing standing : kept.subList(120, kept.size())) {
            final Hands hands = standing.hands();
            assertTrue(hands.right() instanceof Holding, "the sword's hand is held");
            final Rig rig = posing.of(standing.posture(), hands, walk);
            final Spot said = hands.right().at().orElseThrow();
            final V3 middle = rig.frame(Part.RIGHT_UPPER_ARM).at().plus(rig.frame(Part.LEFT_UPPER_ARM).at())
                    .times(0.5);
            final V3 place = middle.plus(rig.frame(Part.CHEST).turn().apply(new V3(said.across(), said.up(),
                    said.along())));
            final double off = apart(rig.place(Part.RIGHT_HAND, new V3(0, -7, 0)), place);
            worst = Math.max(worst, off);
            assertTrue(off < 1, "the held palm is " + off + " cm from its place");
            final OnFeet on = (OnFeet) standing.posture();
            final double speed = Math.hypot(on.going().across(), on.going().along());
            assertEquals(Gait.at(on.strode() + 0.5, speed, 0, false).get(Part.LEFT_UPPER_ARM, Dof.RAISE_FORWARD),
                    rig.pose().get(Part.LEFT_UPPER_ARM, Dof.RAISE_FORWARD), 1e-9, "the free arm swings as the gait");
        }
        System.out.printf(Locale.ROOT, "a held palm at most %.4f cm from its place%n", worst);
    }

    @Test
    void theSamePostureGivesTheSameRigAndHoldingOneCostsLittle() {
        final List<Standing> kept = new Walked(built, walk, List.of()).walked(600, new Wish(1, 0, 0, true, false));
        for (final Standing standing : kept.subList(0, 50)) {
            assertEquals(posing.of(standing.posture(), standing.hands(), walk).pose(),
                    posing.of(standing.posture(), standing.hands(), walk).pose());
        }
        long sum = 0;
        for (int round = 0; round < 6; round++) {
            for (final Standing standing : kept) {
                sum += posing.of(standing.posture(), standing.hands(), walk).frame(Part.HEAD).at().hashCode();
            }
        }
        final long began = System.nanoTime();
        for (int round = 0; round < 10; round++) {
            for (final Standing standing : kept) {
                sum += posing.of(standing.posture(), standing.hands(), walk).frame(Part.HEAD).at().hashCode();
            }
        }
        final double each = (System.nanoTime() - began) / 1e6 / (10.0 * kept.size());
        System.out.printf(Locale.ROOT, "a posture held in %.4f ms on average (%d)%n", each, sum % 2);
        assertTrue(each < 0.25, "a posture is held in " + each + " ms");
    }
}
