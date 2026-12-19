package melons.innocent.grounds.works;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What there is at a spot, of the terrain and of the groundworks in it. The groundworks are asked first: where one has
 * anything to say of the spot, dug out or something of its own, that is the answer and the terrain is never asked.
 * Where none has, it is as the terrain lies. Only the groundworks near a spot are asked, however many there are
 * elsewhere.
 */
public final class Earthly {

    /** How wide the squares of the map are that each groundwork is known to be on, in centimetres. */
    private static final double SQUARE = 5_000;

    /**
     * What there is at a spot.
     *
     * @param solid whether there is anything
     * @param of    the groundwork that says so; none, where it is as the terrain lies
     */
    public record Found(boolean solid, Optional<String> of) {
    }

    /** A square of the map, so many across and along. */
    private record Square(long across, long along) {
    }

    private final Relief terrain;
    private final Map<Square, List<Work>> on = new HashMap<>();

    /** Of {@code terrain} as it lies, with nothing cut out of it, and {@code works} in it. */
    public Earthly(final Relief terrain, final List<Work> works) {
        this.terrain = terrain;
        for (final Work work : works) {
            final Pad cut = work.cut();
            double wide = cut.wide() + cut.out();
            double deep = cut.deep() + cut.out();
            for (final var one : work.put()) {
                wide = Math.max(wide, Math.max(cut.across() - one.least().across(), one.most().across() - cut
                        .across()));
                deep = Math.max(deep, Math.max(cut.along() - one.least().along(), one.most().along() - cut.along()));
            }
            for (long x = square(cut.across() - wide); x <= square(cut.across() + wide); x++) {
                for (long z = square(cut.along() - deep); z <= square(cut.along() + deep); z++) {
                    on.computeIfAbsent(new Square(x, z), none -> new ArrayList<>()).add(work);
                }
            }
        }
    }

    private long square(final double at) {
        return (long) Math.floor(at / SQUARE);
    }

    /** What there is at {@code spot}, in the land's frame. */
    public Found at(final Spot spot) {
        Optional<String> gone = Optional.empty();
        for (final Work work : on.getOrDefault(new Square(square(spot.across()), square(spot.along())), List.of())) {
            final Does does = work.at(spot);
            if (does == Does.ADDS) {
                return new Found(true, Optional.of(work.name()));
            }
            // dug out by one, it may have something of another's in it yet
            gone = does == Does.REMOVES && gone.isEmpty() ? Optional.of(work.name()) : gone;
        }
        return gone.isPresent() ? new Found(false, gone) : new Found(spot.up() <= terrain.made(spot.across(), spot
                .along()), Optional.empty());
    }
}
