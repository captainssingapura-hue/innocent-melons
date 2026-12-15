package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Upright;
import melons.innocent.physics.existences.BodyPlans;

import java.util.ArrayList;
import java.util.List;

/**
 * Two legs carrying a gun: the bot's legs and hips, and where its trunk, arms and head would be, a Gatling gun on
 * a ring. It is of the legs-only plan, so whatever is for two legs it does as the bot does, with the same legs
 * reaching for the same feet; and it has no arms, so what a walk or a hold offers arms is no concern of its. It
 * is walked beside the bot to show that a movement of the legs asks nothing of what is above them.
 *
 * <p>The gun is fixed: it points where the legs face and leans as the hips do. Its barrels do not turn and it
 * fires nothing. Every size of it is in the bot's own frame, for a figure 1.88 m tall, and scaled as its legs are.
 *
 * @param legs the bot whose legs these are
 */
public record GunBot(Bot legs) implements Avatar<BodyPlans.TwoLegged, Biped, Upright> {

    /** How tall the whole of it is, and where its sight is, for a bot of 188; how many barrels, and their ring. */
    private static final double TALL = 146;
    private static final double SIGHT = 141;
    private static final int BARRELS = 6;
    private static final double RING = 5;

    /** The legs of a man of 1.88 m, carrying the gun. */
    public GunBot() {
        this(new Bot());
    }

    @Override
    public Leaf<BodyPlans.TwoLegged> plan() {
        return new BodyPlans.LegsOnly();
    }

    @Override
    public Biped sizes() {
        final Biped whole = legs.sizes();
        final double times = whole.tall() / 188;
        return new Biped(TALL * times, whole.wide(), whole.hips(), whole.stance(), whole.foot(), whole.stride(),
                whole.strides(), SIGHT * times);
    }

    /** It holding {@code posture}: the bot's legs as the bot holds them, and the gun on its hips. */
    @Override
    public List<Courier.Placed> held(final Upright posture) {
        final Framed framed = legs.framed(posture, new Hands());
        final List<Courier.Placed> all = new ArrayList<>();
        for (final Courier.Piece piece : legs.pieces()) {
            if (below(piece.limb())) {
                all.add(new Courier.Placed(legs.finish().of(piece.limb(), piece.tone()),
                        legs.there(framed.stood(), framed.joints(), piece), piece.round(), legs.finish().tint()));
            }
        }
        for (final Courier.Piece piece : gun()) {
            all.add(new Courier.Placed(piece.tone(), legs.there(framed.stood(), framed.joints(), piece),
                    piece.round(), new Vec3(1, 1, 1)));
        }
        return all;
    }

    /** Whether {@code limb} is of a leg. */
    private boolean below(final Limb limb) {
        return switch (limb) {
            case LEFT_LEG, RIGHT_LEG, LEFT_SHIN, RIGHT_SHIN, LEFT_FOOT, RIGHT_FOOT -> true;
            default -> false;
        };
    }

    /** The gun and what carries it, each piece on the hips: across, down from the ground being less than nothing. */
    private List<Courier.Piece> gun() {
        final List<Courier.Piece> gun = new ArrayList<>(List.of(
                new Courier.Piece(Limb.BODY, Tone.GUNMETAL, 34, 14, 22, 0, -97, 0),
                new Courier.Piece(Limb.BODY, Tone.JOINT, 24, 5, 24, 0, -106.5, 0, true),
                new Courier.Piece(Limb.BODY, Tone.STEEL, 20, 10, 26, 0, -114, 0),
                new Courier.Piece(Limb.BODY, Tone.GUNMETAL, 20, 20, 40, 0, -128, -4),
                new Courier.Piece(Limb.BODY, Tone.BRONZE, 15, 15, 6, 0, -128, 19),
                new Courier.Piece(Limb.BODY, Tone.GUNMETAL, 2, 2, 60, 0, -128, 51),
                new Courier.Piece(Limb.BODY, Tone.BRONZE, 14, 14, 3, 0, -128, 70),
                new Courier.Piece(Limb.BODY, Tone.GUNMETAL, 18, 14, 18, -19, -124, -6, true),
                new Courier.Piece(Limb.BODY, Tone.STEEL, 8, 4, 8, -11, -126, -6),
                new Courier.Piece(Limb.BODY, Tone.STEEL, 2, 5, 2, 0, -140.5, -12),
                new Courier.Piece(Limb.BODY, Tone.VISOR, 2.6, 2.6, 2.6, 0, -SIGHT - 3, -12)));
        for (int barrel = 0; barrel < BARRELS; barrel++) {
            final double round = 2 * Math.PI * barrel / BARRELS;
            gun.add(new Courier.Piece(Limb.BODY, Tone.STEEL, 2.6, 2.6, 58, RING * Math.cos(round),
                    -128 + RING * Math.sin(round), 51));
        }
        return gun;
    }
}
