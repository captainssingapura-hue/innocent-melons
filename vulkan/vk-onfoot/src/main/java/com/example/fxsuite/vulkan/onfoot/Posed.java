package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Folding;
import melons.innocent.core.moves.Long;
import melons.innocent.core.moves.Paws;
import melons.innocent.core.moves.Surroundings;
import melons.innocent.core.moves.Trot;
import melons.innocent.core.subworld.Hovering;

import java.util.List;
import java.util.stream.IntStream;

/**
 * The robot dog as it is to be drawn after a tick: its height and tilt on its feet eased so that a step does not make
 * its back jump, its feet where the core sets them down or drawn up under it as it flies, and its arms.
 *
 * @param feet the spot under its middle
 * @param yaw  which way it faces, in degrees
 * @param up   the way up through its back, one long
 * @param paws its feet as the core sets them down
 * @param flew how much of it flies: one in the air, nothing once it has stood a little
 * @param tuck how far its legs are drawn up, from nothing to one
 * @param arms how far its arms are out, from nothing to one
 * @param spun how far its propellers have turned, in degrees
 */
record Posed(Spot feet, double yaw, Spot up, Paws paws, double flew, double tuck, double arms, double spun) {

    /** How quickly its back comes to the height and tilt its feet have it, and its legs up or down, a second. */
    private static final double EASES = 14;
    private static final double TUCKS = 5;
    /** How fast its propellers turn, in degrees a second, and how far out its arms are before they begin to. */
    private static final double SPINS = 1_900;
    private static final double BEGINS = 0.5;
    /** How high over its feet it leans about, where its feet hang and how far they are drawn up, at full size. */
    private static final double MIDDLE = 50;
    private static final double ASIDE = 14;
    private static final double BEFORE = 35;
    private static final double DRAWN = 26;
    private static final int FEET = 4;

    /** It as {@code is} has it, with nothing before it to ease from: a robot of {@code body} in {@code around}. */
    Posed(final Folding is, final Long body, final Surroundings around) {
        this(is.feet(), is.yaw(), new Spot(0, 1, 0), new Trot(body, around).set(is.on()), is.flying() ? 1 : 0,
                is.flying() ? 1 : 0, is.arms().far(), 0);
    }

    /** It a tick later, as {@code is} has it. */
    Posed stepped(final Folding is, final Long body, final Surroundings around, final double seconds) {
        final double share = Math.min(1, EASES * seconds);
        final boolean flies = is.flying();
        // a step is come up and down in a little while, so its back does not jump
        final double risen = flies || is.on().falling() ? 1 : share;
        final Spot there = is.feet();
        final Spot now = new Spot(there.across(), feet.up() + (there.up() - feet.up()) * risen, there.along());
        final Spot tilted = is.air().map(Hovering::up).orElseGet(() -> tilted(is, body));
        // sinking, it reaches down with its feet; else it draws them up
        final double drawn = flies && is.going().up() > -1 ? 1 : 0;
        return new Posed(now, is.yaw(), flies ? tilted : up.plus(tilted.minus(up).times(share)).unit(),
                flies ? paws : flew == 1 ? new Trot(body, around).set(is.on())
                        : new Trot(body, around).stepped(paws, is.on(), seconds),
                flies ? 1 : Math.max(0, flew - TUCKS * seconds),
                tuck + Math.clamp(drawn - tuck, -TUCKS * seconds, TUCKS * seconds), is.arms().far(),
                spun + SPINS * seconds * (flies ? 1 : Math.max(0, is.arms().far() - BEGINS)));
    }

    /** It carried along by what it is on; as it is, where it flies. */
    Posed carried(final Carried by) {
        return flew >= 1 ? this : new Posed(by.spot(feet), yaw + by.degrees(), by.way(up), paws.carried(by), flew, tuck,
                arms, spun);
    }

    /** The way up through its back on its feet: square to the line through its two pairs. */
    private Spot tilted(final Folding is, final Long body) {
        final double round = Math.toRadians(is.yaw());
        final Spot along = new Spot(Math.sin(round), (is.on().front().high() - is.on().rear().high()) / body.span(),
                Math.cos(round));
        return along.cross(new Spot(Math.cos(round), 0, -Math.sin(round))).unit();
    }

    /** How it stands {@code blend} of the way from as it was {@code before}, {@code size} of its full size. */
    Hound.Stood stood(final Posed before, final double blend, final double size) {
        final double faces = before.yaw + ((yaw - before.yaw + 540) % 360 - 180) * blend;
        final Hovering at = new Hovering(between(before.feet, feet, blend), faces, new Spot(0, 0, 0),
                between(before.up, up, blend).unit());
        final double air = before.flew + (flew - before.flew) * blend;
        final double tucked = before.tuck + (tuck - before.tuck) * blend;
        // in the air it leans about its middle, on its feet about them
        final Spot base = at.feet().plus(new Spot(0, MIDDLE * size * air, 0)).minus(at.up().times(MIDDLE * size
                * air));
        final List<Vec3> soles = IntStream.range(0, FEET).mapToObj(foot -> {
            final Spot hangs = base.plus(at.right().times((foot % 2 == 0 ? -ASIDE : ASIDE) * size))
                    .plus(at.up().times(tucked * DRAWN * size))
                    .plus(at.ahead().times((foot < 2 ? BEFORE : -BEFORE) * size));
            final Spot set = between(before.paws.feet().get(foot).at(), paws.feet().get(foot).at(), blend);
            return vec(between(set, hangs, air));
        }).toList();
        return new Hound.Stood(vec(base), vec(at.right()), vec(at.up()), vec(at.ahead()), soles,
                before.arms + (arms - before.arms) * blend, before.spun + (spun - before.spun) * blend);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }

    private Spot between(final Spot was, final Spot is, final double blend) {
        return was.plus(is.minus(was).times(blend));
    }
}
