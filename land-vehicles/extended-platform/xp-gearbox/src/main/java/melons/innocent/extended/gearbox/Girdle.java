package melons.innocent.extended.gearbox;

import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The outline a casting has where it goes round several shafts: a band stretched round a round about each. Drawn
 * further out or in, it is as far from itself all round.
 *
 * @param rounds what it goes round
 */
public record Girdle(List<Round> rounds) {

    private static final int FINE = 144;

    public Girdle {
        rounds = List.copyOf(rounds);
        if (rounds.isEmpty()) {
            throw new IllegalArgumentException("round nothing");
        }
    }

    /**
     * One of what it goes round.
     *
     * @param at     its middle
     * @param radius how far round it is
     */
    public record Round(Spot at, double radius) {
    }

    /** Round one alone. */
    public Girdle(final Spot at, final double radius) {
        this(List.of(new Round(at, radius)));
    }

    /** It, round one more. */
    public Girdle with(final Spot at, final double radius) {
        final List<Round> all = new ArrayList<>(rounds);
        all.add(new Round(at, radius));
        return new Girdle(all);
    }

    /**
     * It, {@code out} further out, less than nought further in: {@code count} spots of it, as seen from {@code middle}
     * evenly round from across toward up.
     */
    public List<Spot> seen(final Spot middle, final int count, final double out) {
        final List<Spot> pins = new ArrayList<>();
        rounds.forEach(r -> pins.addAll(new Outlines(FINE).circle(r.at(), r.radius() + out)));
        final List<Spot> band = new Hull(pins).outline();
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            final double turn = 2 * Math.PI * i / count;
            all.add(met(band, middle, new Spot(Math.cos(turn), Math.sin(turn))));
        }
        return all;
    }

    /** Where what goes {@code way} from {@code middle} meets {@code band}. */
    private Spot met(final List<Spot> band, final Spot middle, final Spot way) {
        for (int i = 0; i < band.size(); i++) {
            final Spot a = band.get(i);
            final Spot side = a.to(band.get((i + 1) % band.size()));
            final Spot to = middle.to(a);
            final double across = way.u() * side.v() - way.v() * side.u();
            if (across > 1e-12) {
                final double far = (to.u() * side.v() - to.v() * side.u()) / across;
                final double along = (to.u() * way.v() - to.v() * way.u()) / across;
                if (far > 0 && along > -1e-9 && along < 1 + 1e-9) {
                    return new Spot(middle.u() + far * way.u(), middle.v() + far * way.v());
                }
            }
        }
        throw new IllegalArgumentException(middle + " is not inside it");
    }
}
