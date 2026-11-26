package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.avatar.look.Gait;
import com.example.fxsuite.avatar.look.Pose;
import com.example.fxsuite.avatar.sim.Body;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;
import melons.innocent.physics.existences.BodyPlans;

import java.util.ArrayList;
import java.util.List;

/**
 * The bot the walks show: a figure built of boxes, as the engine's courier is, but shaped as a man or a woman is
 * ({@code build}), at {@code tall} centimetres to the top of its head. Its shoulders and hips are as wide as its
 * build's; its legs are as long as a person's, thigh and shin, bent at the knee, and its arms, upper arm and forearm,
 * bent at the elbow; each limb narrows from its root to its end, and it has hands and feet. Its head is a toy
 * figure's: a round drum with softened rims and a stud on top, on a short round neck, with two glowing eyes; it has
 * no antenna. It holds the engine's own pose, its knees bent as {@link Knees} works out, its joints where
 * {@link Joints} has them. On its feet, the whole of it stands so that the lower of its feet is on the ground, so it
 * dips and rises through its stride as a walker does. Its jets are in its back, as the courier's are.
 *
 * <p>It is not the engine's figure, and is not a copy of it: the courier is that. Its sizes are general figures for
 * a person of its height, their author's, from general knowledge, not from a survey.
 */
public record Bot(Build build, double tall, Finish finish) implements Avatar<BodyPlans.Humanoid, Biped, Upright> {

    /** How tall it is drawn at its own size, to the top of its head's stud. */
    private static final double OWN = 188;
    /** Where a sole is, in the foot's own frame: how far under the ankle, and its heel and toe, behind and ahead. */
    private static final double SOLE = 9;
    private static final double HEEL = -7;
    private static final double TOE = 19;
    private static final double FLAME = 55;
    /** How far clear of the ground a foot is when its own ground no longer counts: it is swinging, not standing. */
    private static final double SWUNG = 8;
    /** How far its hips come down when it is crouched as far as it goes, at its own size. */
    private static final double CROUCH = 22;
    /** At its own size: the room it takes across, how far a turn of its gait goes strolling and running, its eyes. */
    private static final double ROOM = 64;
    private static final double STROLL = 150;
    private static final double RUN = 260;
    private static final double EYES = 160;

    /** Its joints as it stands, and how far the whole of it is lowered to bring its lower sole to its ground. */
    private record Stood(Joints joints, double planted) {
    }

    /** A man, 1.88 m, finished in metal. */
    public Bot() {
        this(Build.MAN);
    }

    /** Of {@code build}, as tall as it stands: a man finished in metal, a woman in metallic pink. */
    public Bot(final Build build) {
        this(build, build.tall(), build == Build.WOMAN ? Finish.ROSE : Finish.GILT);
    }

    /** Every part of it, each in its limb's own frame: down the way its second number grows. */
    public List<Courier.Piece> pieces() {
        final List<Courier.Piece> all = new ArrayList<>(trunk());
        all.addAll(head());
        final double legs = build.legs();
        for (final Limb leg : List.of(Limb.LEFT_LEG, Limb.RIGHT_LEG)) {
            all.add(new Courier.Piece(leg, Tone.JOINT, 14 * legs, 12, 15 * legs, 0, 2, 0));
            all.add(new Courier.Piece(leg, Tone.SHELL, 15 * legs, 22, 16 * legs, 0, 12, 0.5));
            all.add(new Courier.Piece(leg, Tone.SHELL, 12.5 * legs, 19, 13.5 * legs, 0, 32.5, 0));
        }
        for (final Limb shin : List.of(Limb.LEFT_SHIN, Limb.RIGHT_SHIN)) {
            all.add(new Courier.Piece(shin, Tone.JOINT, 11 * legs, 10, 12 * legs, 0, 0, 0));
            all.add(new Courier.Piece(shin, Tone.SHELL, 11.5 * legs, 20, 12.5 * legs, 0, 13, -1));
            all.add(new Courier.Piece(shin, Tone.SHELL, 8.5 * legs, 17, 9 * legs, 0, 31.5, -0.5));
            all.add(new Courier.Piece(shin, Tone.JOINT, 7.5 * legs, 6, 8 * legs, 0, 42, 0));
            all.add(new Courier.Piece(shin == Limb.LEFT_SHIN ? Limb.LEFT_FOOT : Limb.RIGHT_FOOT, Tone.SHELL,
                    10 * legs, 7, TOE - HEEL, 0, SOLE - 3.5, (TOE + HEEL) / 2));
        }
        final double arms = build.arms();
        for (final Limb arm : List.of(Limb.LEFT_ARM, Limb.RIGHT_ARM)) {
            all.add(new Courier.Piece(arm, Tone.JOINT, 12 * arms, 12 * arms, 12 * arms, 0, 0, 0));
            all.add(new Courier.Piece(arm, Tone.SHELL, 9.5 * arms, 26, 10 * arms, 0, 16, 0));
        }
        for (final Limb forearm : List.of(Limb.LEFT_FOREARM, Limb.RIGHT_FOREARM)) {
            all.add(new Courier.Piece(forearm, Tone.JOINT, 8 * arms, 7, 8 * arms, 0, 0, 0));
            all.add(new Courier.Piece(forearm, Tone.SHELL, 8.5 * arms, 13, 8.5 * arms, 0, 9.5, 0));
            all.add(new Courier.Piece(forearm, Tone.SHELL, 7 * arms, 9, 6.5 * arms, 0, 20.5, 0));
            all.add(new Courier.Piece(forearm, Tone.JOINT, 5.5 * arms, 3, 5 * arms, 0, 26.5, 0));
            all.add(new Courier.Piece(forearm, Tone.JOINT, 3 * arms, 18, 8.5 * arms, 0, 37, 0));
        }
        return all;
    }

    /** Its pelvis, waist, chest and chest plate, as wide as its build has them. */
    private List<Courier.Piece> trunk() {
        return List.of(
                new Courier.Piece(Limb.BODY, Tone.TRIM, build.pelvis(), 16, 22, 0, -97, 0),
                new Courier.Piece(Limb.BODY, Tone.JOINT, build.waist(), 14, 18, 0, -112, 0),
                new Courier.Piece(Limb.BODY, Tone.TRIM, build.chest(), 34, build.chestDeep(), 0, -136, 0),
                new Courier.Piece(Limb.BODY, Tone.SHELL, build.chest() * 0.7, 16, 1.5, 0, -140,
                        build.chestDeep() / 2 + 0.75));
    }

    /**
     * Its head, a toy figure's: a short round neck, a round head with softened rims, a round stud on top, and two
     * eyes that glow, set into the front of the head.
     */
    private List<Courier.Piece> head() {
        return List.of(
                new Courier.Piece(Limb.HEAD, Tone.JOINT, 10, 8, 10, 0, 1, 0, true),
                new Courier.Piece(Limb.HEAD, Tone.SHELL, 20, 19, 20, 0, -12.5, 0, true),
                new Courier.Piece(Limb.HEAD, Tone.SHELL, 11, 4.5, 11, 0, -24.25, 0, true),
                new Courier.Piece(Limb.HEAD, Tone.VISOR, 2.4, 3.2, 1.2, -3.6, -14, 9.6),
                new Courier.Piece(Limb.HEAD, Tone.VISOR, 2.4, 3.2, 1.2, 3.6, -14, 9.6));
    }

    /**
     * Every part of it as it is drawn, standing where {@code body} is, holding {@code pose}, its jets firing as hard
     * as {@code thrust} says, in the world as the renderer has it: up the way the second number grows. Each part is
     * placed in the engine's frame, and the whole is then turned over, as the courier is.
     */
    public List<Courier.Placed> placed(final Body body, final double thrust, final Pose pose) {
        return placed(body, thrust, pose, false);
    }

    /**
     * The same, and in a jump, where {@code otherLeg} says so, with its legs changed about: the knee raised that
     * would have trailed. On its feet and flying it is as it would be anyway.
     */
    public List<Courier.Placed> placed(final Body body, final double thrust, final Pose pose,
                                       final boolean otherLeg) {
        return placed(body, thrust, pose, otherLeg, (x, z) -> 0);
    }

    /**
     * The same, standing on ground that may be higher under one foot than the other, as {@code trodden} says: each
     * foot that bears on the ground is on its own ground, the leg on the higher ground folded at hip and knee, and
     * the whole of it as low as the lower foot needs. A foot swinging clear of the ground goes as it would on the
     * level. In the air it is as it would be anyway.
     */
    public List<Courier.Placed> placed(final Body body, final double thrust, final Pose pose,
                                       final boolean otherLeg, final Trodden trodden) {
        return placed(body, thrust, pose, otherLeg, new Footing(trodden));
    }

    @Override
    public Biped sizes() {
        final double times = tall / OWN;
        return new Biped(tall, ROOM * times, Joints.HIP * times, 2 * build.hips() * times, (TOE - HEEL) * times,
                STROLL * times, RUN * times, EYES * times);
    }

    /**
     * It holding {@code posture}, in its own frame. Its feet are where the posture has them: each on its own
     * ground, its sole lying as that ground faces, and the whole of it crouched as far as the posture says. In the
     * air the leg the posture says leads is the one raised. Its limbs still swing as the old engine's gait swings
     * them, asked of a body going as the posture goes and as far through its gait; the core's own stride replaces
     * that.
     */
    @Override
    public List<Courier.Placed> held(final Upright posture) {
        final Spot going = posture.going();
        final Body body = new Body(new com.example.fxsuite.avatar.sim.Vec3(0, 0, 0), 0, 0, going.along(),
                going.across(), 0, going.up(), posture instanceof OnJets, posture instanceof OnFeet,
                posture.strode() * 2 * Math.PI, 0);
        final Pose pose = Gait.of(body, 0, 0);
        return switch (posture) {
            case OnFeet on -> placed(body, 0, pose, false, new Footing(on));
            case InTheAir in -> placed(body, 0, pose, in.leads() == Leg.LEFT, new Footing((x, z) -> 0));
            case OnJets jets -> placed(body, jets.thrust(), pose, false, new Footing((x, z) -> 0));
        };
    }

    /** The same, on its feet as {@code footing} says. */
    private List<Courier.Placed> placed(final Body body, final double thrust, final Pose pose,
                                        final boolean otherLeg, final Footing footing) {
        final boolean changed = otherLeg && !body.grounded() && !body.flying();
        final Knees knees = new Knees(body);
        final Joints level = new Joints(pose, changed ? knees.changed() : knees, build, changed);
        final Mat4 stands = new Mat4(new Vec3(body.position().x(), body.position().y(), body.position().z()))
                .times(new Turned(new Vec3(0, 1, 0), body.yaw()).matrix())
                .times(new Sized(tall / OWN).matrix());
        final Stood afoot = body.grounded() && !body.flying() ? stood(level, stands, footing) : new Stood(level, 0);
        final Joints joints = afoot.joints();
        final Mat4 stood = stands.times(new Mat4(new Vec3(0, -afoot.planted(), 0)));
        final List<Courier.Placed> all = new ArrayList<>();
        for (final Courier.Piece piece : pieces()) {
            all.add(new Courier.Placed(finish.of(piece.limb(), piece.tone()), there(stood, joints, piece),
                    piece.round(), finish.tint()));
        }
        if (finish != Finish.PLAIN) {
            for (final Courier.Piece jet : jets(thrust)) {
                all.add(new Courier.Placed(jet.tone(), there(stood, joints, jet)));
            }
        }
        return all;
    }

    /**
     * {@code placed}, which is its parts as they are drawn, without those of its head: what it sees of itself from
     * its own eyes, where its head, being round them, is not before them.
     */
    public List<Courier.Placed> headless(final List<Courier.Placed> placed) {
        final List<Courier.Piece> pieces = pieces();
        final List<Courier.Placed> rest = new ArrayList<>();
        for (int part = 0; part < placed.size(); part++) {
            if (part >= pieces.size() || pieces.get(part).limb() != Limb.HEAD) {
                rest.add(placed.get(part));
            }
        }
        return rest;
    }

    /**
     * It on its feet: holding the pose {@code level} gives it, each foot asked what ground is under it where it
     * stands as {@code stands} says. A foot bears on its ground the less the further it swings clear; the foot on
     * the higher ground is raised by the difference; and the whole is lowered until the lower of its soles, each
     * against its own ground, is on it. A sole that bears is laid on its ground, where it is said to be, to lie as
     * that faces; and
     * crouched, both legs are folded by as much more and the whole comes down with them. On level ground and not
     * crouched it is as it always was.
     */
    private Stood stood(final Joints level, final Mat4 stands, final Footing footing) {
        final List<Limb> feet = List.of(Limb.LEFT_FOOT, Limb.RIGHT_FOOT);
        final List<Spot> faces = List.of(footing.left(), footing.right());
        final double planted = Math.max(lowest(level, feet.get(0)), lowest(level, feet.get(1)));
        final double[] ground = new double[2];
        final double[] laid = new double[2];
        for (int foot = 0; foot < 2; foot++) {
            final Mat4 sole = stands.times(level.of(feet.get(foot)))
                    .times(new Mat4(new Vec3(0, SOLE, (HEEL + TOE) / 2)));
            final double bears = Math.max(0, 1 - (planted - lowest(level, feet.get(foot))) / SWUNG);
            ground[foot] = bears * footing.trodden().under(sole.at(0, 3), sole.at(2, 3)) / (tall / OWN);
            laid[foot] = footing.laid() ? bears : 0;
        }
        final double lower = Math.min(ground[0], ground[1]);
        final double folded = footing.crouch() * CROUCH;
        final Uneven uneven = new Uneven(ground[0] - lower + folded, ground[1] - lower + folded);
        final Soles soles = new Soles(footing.pitch(faces.get(0)), footing.roll(faces.get(0)), laid[0],
                footing.pitch(faces.get(1)), footing.roll(faces.get(1)), laid[1]);
        if (uneven.level() && soles.level()) {
            return new Stood(level, planted + lower);
        }
        final Joints joints = level.on(uneven).tilted(soles);
        return new Stood(joints, Math.max(lowest(joints, feet.get(0)) + ground[0],
                lowest(joints, feet.get(1)) + ground[1]));
    }

    /**
     * How far below the figure's own ground the sole of {@code foot} comes, holding the pose {@code joints} gives
     * it: less than nothing where it is above it, as a stride lifts it. The lower of its heel and its toe; or,
     * where its soles are turned to lie on a slope, its middle, the slope being lower under one end and higher
     * under the other by as much as the sole is turned.
     */
    private double lowest(final Joints joints, final Limb foot) {
        if (!joints.soles().level()) {
            return joints.of(foot).times(new Mat4(new Vec3(0, SOLE, (HEEL + TOE) / 2))).at(1, 3);
        }
        double lowest = Double.NEGATIVE_INFINITY;
        for (final double along : new double[] {HEEL, TOE}) {
            lowest = Math.max(lowest, joints.of(foot).times(new Mat4(new Vec3(0, SOLE, along))).at(1, 3));
        }
        return lowest;
    }

    /** Its jets: two, set into its back either side of its spine, each a housing, a nozzle and, firing, a flame. */
    private List<Courier.Piece> jets(final double thrust) {
        final List<Courier.Piece> jets = new ArrayList<>();
        final double back = -(build.chestDeep() / 2 + 4);
        for (final double side : new double[] {-7.5, 7.5}) {
            jets.add(new Courier.Piece(Limb.BODY, Tone.GUNMETAL, 9, 24, 8, side, -136, back));
            jets.add(new Courier.Piece(Limb.BODY, Tone.BRONZE, 7, 5, 7, side, -121.5, back));
            if (thrust > 0) {
                final double flame = FLAME * thrust;
                jets.add(new Courier.Piece(Limb.BODY, Tone.FLAME, 4.5, flame, 4.5, side, -119 + flame / 2, back));
            }
        }
        return jets;
    }

    /** What takes a unit box or drum to where {@code piece} is, standing as {@code stood} says, turned over. */
    private Mat4 there(final Mat4 stood, final Joints joints, final Courier.Piece piece) {
        final Mat4 inEngine = stood.times(joints.of(piece.limb()))
                .times(new Mat4(new Vec3(piece.x(), piece.y(), piece.z())))
                .times(new Sized(piece.across(), piece.up(), piece.along()).matrix());
        // the engine counts height down and the renderer up: turned over, as the courier is
        final Mat4 over = new Sized(1, -1, 1).matrix();
        return over.times(inEngine).times(over);
    }
}
