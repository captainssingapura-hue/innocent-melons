package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.GunBot;
import com.example.fxsuite.vulkan.bench.subject.Melon;
import com.example.fxsuite.vulkan.bench.subject.Tone;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.Slab;

import java.util.ArrayList;
import java.util.List;

/**
 * What a trial is drawn as: each kind of figure as the figure it is, and each loose thing as what figures are
 * made of, so that a walk draws them with its figures and they cast shadows as figures do. A bot is the walk's
 * own bot, with what is in its hands; the gun's legs are the gun's legs. A loose box is a box of timber's brown,
 * and a loose round thing a melon of slices, its long way across.
 *
 * @param bot the bot the figures with hands are
 * @param gun the legs carrying a gun
 */
record Drawn(Bot bot, GunBot gun) {

    /** The figures of a walk whose own bot is {@code bot}. */
    Drawn(final Bot bot) {
        this(bot, new GunBot());
    }

    /** How big a figure of {@code kind} is. */
    Biped sizes(final Kind kind) {
        return kind == Kind.GUN ? gun.sizes() : bot.sizes();
    }

    /** A figure of {@code kind} with {@code holds} in its hands, in its own frame, held as said. */
    List<Courier.Placed> held(final Kind kind, final List<Leaf<?>> holds, final Upright posture, final Hands hands) {
        return kind == Kind.GUN ? gun.held(posture, hands) : new Dressed(bot, holds).held(posture, hands);
    }

    /** A loose thing where it is in the world. */
    List<Courier.Placed> thing(final Rigid rigid, final Placed placed) {
        final Mat4 stands = stands(placed);
        return switch (rigid.shape()) {
            case Box box -> List.of(boxed(stands, box));
            case Slab slab -> List.of(boxed(stands, slab.box()));
            case Ellipsoid round -> new Melon(1).shaped(stands, round.across(), Math.max(round.up(), round.along()));
            default -> List.of();
        };
    }

    private Courier.Placed boxed(final Mat4 stands, final Box box) {
        return new Courier.Placed(Tone.PAINT, stands.times(new Sized(box.across(), box.up(), box.along()).matrix()),
                false, new Vec3(0.45, 0.30, 0.16));
    }

    /** Where a thing placed so stands, as the card is told it. */
    private Mat4 stands(final Placed placed) {
        final Turn back = placed.turned().back();
        final Spot across = back.turned(new Spot(1, 0, 0));
        final Spot up = back.turned(new Spot(0, 1, 0));
        final Spot along = back.turned(new Spot(0, 0, 1));
        return new Mat4(new Vec3(placed.at().across(), placed.at().up(), placed.at().along())).times(new Mat4(
                new Vec3(across.across(), across.up(), across.along()), new Vec3(up.across(), up.up(), up.along()),
                new Vec3(along.across(), along.up(), along.along())));
    }

    /** Who walks with the figure in {@code trial}, as walkers: each as big as its kind, with its kind in its hands. */
    List<Beside> beside(final Trial trial) {
        final List<Beside> others = new ArrayList<>();
        for (final Trial.Figure figure : trial.beside()) {
            others.add(new Beside(figure.kind().called() + ", " + (others.size() + 1), sizes(figure.kind()),
                    figure.kind().holds(), figure.right(), figure.behind()));
        }
        return others;
    }
}
