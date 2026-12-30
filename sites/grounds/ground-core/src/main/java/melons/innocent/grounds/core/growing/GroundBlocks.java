package melons.innocent.grounds.core.growing;

import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The blocks of ground of a land with groundworks on it, for whoever finds the blocks first and asks each of them for
 * what is finer. All that grows on the land is on one block and no other. A square of terrain may be of any size: what
 * grows on it is the same however the land is parted.
 *
 * @param natural the land as nature left it
 * @param grounds whose its ground is
 */
public record GroundBlocks(Relief natural, Grounds grounds) {

    /** Farther than any land reaches, in centimetres. */
    private static final double EVERYWHERE = 1e12;

    /** Those of a land, and of groundworks by their names, each with the ground it takes. */
    public GroundBlocks(final Relief natural, final Map<String, Claim> claims) {
        this(natural, new Grounds(claims));
    }

    /** The groundworks that may have ground in {@code box}, by their names: too many perhaps, and none too few. */
    public Collection<String> works(final Bounds box) {
        return grounds.near(box);
    }

    /** What grows on all the terrain, taken as one block, where no groundwork has the ground. */
    public Grows terrain() {
        return terrain(new Bounds(new Spot(-EVERYWHERE, -EVERYWHERE, -EVERYWHERE), new Spot(EVERYWHERE, EVERYWHERE,
                EVERYWHERE)));
    }

    /**
     * All that grows on the land, on every block of it: only for a land small enough for such a list, and which knows
     * nothing of its woods.
     */
    public List<Grown> all() {
        final double reach = Math.max(natural.side(), natural.deep()) / 2;
        final List<Grown> all = new ArrayList<>(terrain().standing(0, 0, reach));
        all.addAll(terrain().low(0, 0, reach));
        grounds.rounds().forEach((name, round) -> {
            final Spot middle = round.middle();
            final Spot size = round.most().minus(round.least());
            final double about = Math.max(size.across(), size.along()) / 2;
            all.addAll(work(name).standing(middle.across(), middle.along(), about));
            all.addAll(work(name).low(middle.across(), middle.along(), about));
        });
        return all;
    }

    /** What grows on each block that has ground in a square, seen from over it: its terrain, and every groundwork. */
    public List<Grows> about(final Bounds square) {
        final List<Grows> about = new ArrayList<>(List.of(terrain(square)));
        works(square).forEach(name -> about.add(work(name)));
        return about;
    }

    /** What grows on the terrain of a square, seen from over it, where no groundwork has the ground. */
    public Grows terrain(final Bounds square) {
        return asked("terrain " + square, new Its.Terrain(square, grounds));
    }

    /** What grows on the ground that the groundwork called {@code name} has. */
    public Grows work(final String name) {
        return asked(name, new Its.Groundwork(name, grounds));
    }

    private Grows asked(final String address, final Its ground) {
        final GroundBlock block = new GroundBlock();
        final Flora flora = new Flora();
        final Existence one = block.existence(address, ground);
        final Existence wild = new Existence(flora.id(), Map.of(flora.land(), natural));
        final Map<Attribute, Slot> slots = new HashMap<>(block.slots());
        slots.putAll(flora.slots());
        final Ask ask = new Ask(one.id(), block.grows());
        final Resolved answer = new Resolver(new Plan(slots), wanted -> Map.of(one.id(), one, wild.id(), wild))
                .resolved(List.of(ask));
        if (!answer.problems().isEmpty()) {
            throw new IllegalStateException(String.join("; ", answer.problems()));
        }
        return answer.value(ask, Grows.class).orElseThrow();
    }
}
