package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The surface ahead: from a spot, along one way over the ground, as a list of pieces in order, a piecewise function of
 * the distance along it whatever supplies each piece. It is good for anywhere on its line, so it is kept as a figure
 * goes along it.
 *
 * @param start     where it was read from, as high as the surface there
 * @param way       the way it goes over the ground, one long
 * @param far       how far it was read, in centimetres
 * @param stretches its pieces, the nearest first
 */
public record Section(Spot start, Spot way, double far, List<Stretch> stretches) {

    /** How near its way another way is to be the same, and how far off its line a spot may be. */
    private static final double SAME = 0.99999;
    private static final double BESIDE = 1;

    public Section {
        stretches = List.copyOf(stretches);
    }

    /** How far along it {@code spot} is. */
    public double along(final Spot spot) {
        return (spot.across() - start.across()) * way.across() + (spot.along() - start.along()) * way.along();
    }

    /** The spot so far along it, as high as {@code up}. */
    public Spot at(final double along, final double up) {
        return new Spot(start.across() + way.across() * along, up, start.along() + way.along() * along);
    }

    /** How far along it is gone with nothing but following and stepping: to its first gap, its end, or all read. */
    public double followed() {
        return stretches.stream().filter(stretch -> stretch instanceof Stretch.Gap || stretch instanceof Stretch.End)
                .mapToDouble(Stretch::from).findFirst().orElse(far);
    }

    /** What keeps it from being gone along further than it is followed, if it was not only read no further. */
    public Optional<Stretch.Why> stops() {
        return stretches.stream().flatMap(stretch -> switch (stretch) {
            case Stretch.Gap gap -> Stream.of(gap.why());
            case Stretch.End end -> Stream.of(end.why());
            default -> Stream.<Stretch.Why>empty();
        }).findFirst();
    }

    /** Whether it goes {@code onward}. */
    public boolean goes(final Spot onward) {
        return onward.dot(way) > SAME;
    }

    /** Whether it still says what is ahead of {@code spot} going {@code onward}, with {@code need} of it left. */
    public boolean serves(final Spot spot, final Spot onward, final double need) {
        final double along = along(spot);
        final double beside = Math.abs((spot.across() - start.across()) * way.along()
                - (spot.along() - start.along()) * way.across());
        return goes(onward) && beside < BESIDE && along >= 0 && along <= followed()
                && (followed() < far || far - along >= need);
    }

    /** It in words, as {@code spot} has it ahead. */
    public String said(final Spot spot) {
        final double along = along(spot);
        return stretches.stream().filter(stretch -> stretch.to() >= along).map(stretch -> said(stretch, along))
                .collect(Collectors.joining("; "));
    }

    private String said(final Stretch stretch, final double along) {
        return switch (stretch) {
            case Stretch.Curve curve -> String.format(Locale.ENGLISH, "%s for %.0f cm", curve.first().on().provider(),
                    curve.to() - Math.max(along, curve.from()));
            case Stretch.Riser riser -> String.format(Locale.ENGLISH, "%s %.0f cm", riser.by() > 0 ? "up" : "down",
                    Math.abs(riser.by()));
            case Stretch.Gap gap -> String.format(Locale.ENGLISH, "nothing for %.0f cm, then %.0f cm %s", gap.wide(),
                    Math.abs(gap.up()), gap.up() >= 0 ? "higher" : "lower");
            case Stretch.End end -> switch (end.why()) {
                case DROP -> "a drop";
                case BARRED -> "something in the way";
                case STEEP -> "too steep";
                case NARROW -> "too narrow";
            };
        };
    }
}
