package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The still water of a land: that of the lakes in its own shape, and the top of each pool dug in it, as flat pieces
 * lying at the pool's level wherever its bed is under that, each corner knowing how deep the land lies under it. Its
 * edge is where the bed comes up to the level, exactly, so it meets the bank it is drawn against. Worked out from the
 * land alone, with no card.
 */
public record Still(Relief land) {

    /**
     * A piece of a water's top.
     *
     * @param corners its corners going round: all at the water's level for a pool, on the land for a sheet laid on it
     * @param deep    how deep the land lies under each, in centimetres, never less than nothing
     */
    public record Wet(List<Spot> corners, List<Double> deep) {
    }

    /** A pool's water: where its middle is, at its level, and its pieces. */
    public record Lying(Spot middle, List<Wet> pieces) {
    }

    /** All of it: the water of each pool, and what the heights know of with no bed dug. */
    public List<Lying> waters() {
        final List<Lying> all = new ArrayList<>(dug());
        land.heights().ifPresent(heights -> all.addAll(undug(heights.waters(land::high))));
        return all;
    }

    /** As much of {@code waters} as is not where a pool or a lake already has its own water. */
    public List<Lying> outside(final List<Lying> waters) {
        return undug(lakes().map(lakes -> lakes.others(waters)).orElse(waters));
    }

    private Optional<Lakes> lakes() {
        return land.heights().flatMap(Heights::lakes);
    }

    private List<Lying> undug(final List<Lying> waters) {
        return waters.stream().filter(water -> land.pads().stream().noneMatch(pad -> pad.stands().isPresent() && pad
                .holds(water.middle().across(), water.middle().along()))).toList();
    }

    /** The water of each lake in the land's own shape, and of each pool dug in it that has any. */
    public List<Lying> pools() {
        final List<Lying> all = new ArrayList<>(lakes().map(Lakes::waters).orElse(List.of()));
        all.addAll(dug());
        return all;
    }

    private List<Lying> dug() {
        final List<Lying> all = new ArrayList<>();
        for (final Dug pad : land.pads()) {
            if (pad.stands().isPresent()) {
                final double level = pad.stands().getAsDouble();
                final List<Wet> pieces = pad.flats().stream().map(flat -> under(flat, level)).filter(wet -> wet.corners()
                        .size() >= 3).toList();
                if (!pieces.isEmpty()) {
                    final Spot middle = pad.round().least().plus(pad.round().most()).times(0.5);
                    all.add(new Lying(new Spot(middle.across(), level, middle.along()), pieces));
                }
            }
        }
        return all;
    }

    /** As much of a flat piece of a bed as is under a level, raised to it. */
    private Wet under(final Flat flat, final double level) {
        final List<Spot> corners = new ArrayList<>();
        final List<Spot> all = flat.corners();
        for (int at = 0; at < all.size(); at++) {
            final Spot here = all.get(at);
            final Spot next = all.get((at + 1) % all.size());
            if (here.up() <= level) {
                corners.add(here);
            }
            if (here.up() < level != next.up() < level && here.up() != level && next.up() != level) {
                final double share = (level - here.up()) / (next.up() - here.up());
                corners.add(here.plus(next.minus(here).times(share)));
            }
        }
        return new Wet(corners.stream().map(spot -> new Spot(spot.across(), level, spot.along())).toList(), corners
                .stream().map(spot -> Math.max(0, level - Math.min(spot.up(), land.high(spot.across(), spot
                        .along())))).toList());
    }
}
