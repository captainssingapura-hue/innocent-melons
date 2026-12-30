package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Moves;

/**
 * Moved by rotors, which a computer tells how hard to lift it and turn it, from how it is asked to go.
 *
 * @param before  as the tick found it
 * @param lifting its rotors
 * @param kept    what is kept in mind for whoever flies it
 * @param high    how high it is over what is under it
 * @param asked   what it is told
 */
record ByRotors(Flight before, Lifting lifting, Kept kept, double high, Asked asked) implements Mover {

    @Override
    public double pushed(final Body body, final Supply supply, final boolean stands, final double seconds) {
        final Rolling rolling = new Rolling(before.craft(), asked);
        final boolean rolls = stands && rolling.rolls(supply);
        final Moment now = new Moment(before, over(body.moves()), kept, high);
        final Computer.Wants wants = rolls ? rolling.wants(body, before.gravity(), before.helped().round().turns(now,
                asked)) : lifting.wants(new Computer(before.helped(), lifting, supply), body, now, asked);
        final double takes = lifting.begun(body, wants, stands && !rolls, seconds);
        final double share = Math.min(1, Math.min(before.craft().watts(), supply.most()) / Math.max(1, takes));
        lifting.turned(body, share, seconds);
        return takes * share;
    }

    /** As it goes over the ground: {@code seen} is how it goes through the air. */
    private Moves over(final Moves seen) {
        return new Moves(seen.at(), seen.turned(), seen.goes().plus(before.air().goes()), seen.spins());
    }

    @Override
    public List<Spin> spins() {
        return lifting.spins();
    }

    @Override
    public Craft craft(final Craft was, final boolean stands, final double seconds) {
        return lifting.craft(was, stands, seconds);
    }

    @Override
    public Controls controls() {
        return lifting.controls(before.controls());
    }
}
