package melons.innocent.grounds.stated;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The ice on the still waters of a land in a month: as thick as the winter makes it where a water lies and as deep as
 * that is, with snow on it where snow lies on the land there. Each is frozen all over or not at all.
 *
 * @param clime  what the month comes to; nothing, where none is said, and then every water is open
 * @param base   how high over the sea their nothing is, in metres
 * @param raised how far up the climate is moved, in metres
 */
record Icing(Supplier<Optional<Clime>> clime, double base, double raised) {

    /** How deep a water is taken to be on the whole where less is known of it, in metres. */
    private static final double UNKNOWN = 2;
    /** How deep snow must be to be seen on ice, in centimetres. */
    private static final double COVERS = 3;

    /** {@code all} as they are now. */
    List<Iced> on(final List<Still.Lying> all) {
        final Optional<Clime> now = clime.get();
        return all.stream().map(one -> now.map(it -> iced(it, one)).orElseGet(() -> new Iced(one))).toList();
    }

    private Iced iced(final Clime now, final Still.Lying water) {
        final double metres = base + water.middle().up() / 100 - raised;
        return new Iced(water, now.ice().at(metres, Math.max(UNKNOWN, deep(water) / 100)), now.snow().at(metres)
                >= COVERS);
    }

    /** How deep it is on the whole, in centimetres. */
    private double deep(final Still.Lying water) {
        double all = 0;
        double wide = 0;
        for (final Still.Wet wet : water.pieces()) {
            final double here = wide(wet.corners());
            wide += here;
            all += here * wet.deep().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        }
        return wide > 0 ? all / wide : 0;
    }

    /** How much of the level a piece takes. */
    private double wide(final List<Spot> corners) {
        double twice = 0;
        for (int at = 0; at < corners.size(); at++) {
            final Spot here = corners.get(at);
            final Spot next = corners.get((at + 1) % corners.size());
            twice += here.across() * next.along() - next.across() * here.along();
        }
        return Math.abs(twice) / 2;
    }
}
