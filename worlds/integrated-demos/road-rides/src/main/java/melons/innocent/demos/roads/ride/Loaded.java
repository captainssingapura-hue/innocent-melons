package melons.innocent.demos.roads.ride;

import java.util.Optional;
import java.util.Set;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.flying.Boxed;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Load;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.free.Moves;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.onboard.Lookout;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.vehicles.mocks.Cargo;

/**
 * What an aircraft is given to carry, on its hook.
 *
 * @param cargo what that is
 */
record Loaded(Cargo cargo) {

    /** What a step holds where something is to be carried, its number after it, the first one. */
    static final String SLING = "SLING-";
    /** How much further than its rotors its rope reaches, and is clear of them, in metres. */
    private static final double ROPE = 5;
    private static final double CLEAR = 1;
    /** From how far over the land, besides what hangs, it is given it hanging. */
    private static final double HIGH = 2;

    /** What {@code step} holds, if anything. */
    record Told(Set<String> held) {

        Optional<Loaded> loaded() {
            return held.stream().filter(one -> one.startsWith(SLING)).map(one -> Integer.parseInt(one.substring(SLING
                    .length()))).filter(one -> one > 0 && one <= Cargo.values().length).map(one -> new Loaded(Cargo
                            .values()[one - 1])).findFirst();
        }
    }

    Load load() {
        return new Boxed(cargo.mass(), cargo.size()).load();
    }

    /** Whether that is what {@code slung} is. */
    boolean is(final Slung slung) {
        return slung.load().mass() == cargo.mass();
    }

    /**
     * {@code now}, of {@code sheet}, with it: hanging under it, if it is high enough over what {@code lies} there, or
     * standing beside it, clear of its rotors.
     */
    Flight given(final Flight now, final Sheet sheet, final Lookout lies) {
        final Craft craft = now.craft();
        final double wide = craft.fans().stream().mapToDouble(fan -> Math.abs(fan.at().across()) + fan.reach() * Math
                .abs(fan.faces().up())).max().orElse(0);
        final double belly = sheet.blocks().stream().filter(block -> block.sort() == Block.Sort.BODY).mapToDouble(block
                -> block.least().up()).min().orElse(0);
        final Spot hook = new Spot(0, belly - craft.middle().up(), 0);
        final Load load = load();
        final double rope = wide + ROPE;
        final Spot from = now.moves().at().plus(now.moves().turned().turned(hook));
        final double under = rope + load.ring() + load.foot();
        if (from.up() - lies.tops(from) > under + HIGH) {
            return now.carrying(Optional.of(new Slung(load, hook, rope, new Moves(from.minus(new Spot(0, rope + load
                    .ring(), 0)), turned(now), now.moves().goes(), new Spot(0, 0, 0)), true, now.round())));
        }
        final Spot ahead = new Spot(now.ahead().across(), 0, now.ahead().along()).unit();
        final Spot beside = now.nought().plus(new Spot(ahead.along(), 0, -ahead.across()).times(wide + CLEAR + cargo
                .size().across() / 2));
        final Spot at = new Spot(beside.across(), lies.tops(beside) + load.foot() + CLEAR / 10, beside.along());
        final Slung slung = new Slung(load, hook, rope, new Moves(at, turned(now)), true, now.round());
        return now.carrying(Optional.of(slung.ring().minus(from).length() < rope ? slung : new Slung(load, hook, rope,
                slung.moves(), false, now.round())));
    }

    private Turn turned(final Flight now) {
        return new Turn(new Spot(0, 1, 0), Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    /**
     * It as it is drawn at a moment, in centimetres.
     *
     * @param cargo  what it is
     * @param ring   how far over its middle its slings come together, in metres
     * @param at     where its middle is
     * @param turned how it is turned
     * @param hook   where the hook is
     * @param rope   how long the rope is
     * @param on     whether it is on that
     */
    record Shown(Cargo cargo, double ring, Vec3 at, Turn turned, Vec3 hook, double rope, boolean on) {
    }
}
