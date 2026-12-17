package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.standard.defaults.Answer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The ground a piece of road has between it and the other way: all of it, wherever the two face each other, if it is
 * this one that has it and not the other. Whoever has more to say of it has it; or else the faster of them.
 *
 * @param shared    the piece, with those it shares ground with
 * @param facing    what faces it
 * @param furnished what says how the ground is laid
 */
record Paddings(Shared shared, Facing facing, Furnished furnished) implements Scalar {

    /** How often where the two begin to face each other is halved to, between two rows. */
    private static final int HALVED = 9;

    List<Padded> padded() {
        final List<Padded> padded = new ArrayList<>();
        final List<Row> rows = shared.piece().rows();
        Optional<Facing.Across> before = facing.of(rows.getFirst());
        for (int k = 1; k < rows.size(); k++) {
            final Optional<Facing.Across> after = facing.of(rows.get(k));
            if (shared.on(k) == CarrierType.EARTH) {
                along(rows.get(k - 1), before, rows.get(k), after).ifPresent(padded::add);
            }
            before = after;
        }
        return padded;
    }

    private Optional<Padded> along(final Row one, final Optional<Facing.Across> from, final Row other,
                                   final Optional<Facing.Across> to) {
        if (from.isPresent() && to.isPresent()) {
            return laid(one, from.get(), other, to.get());
        } else if (from.isPresent()) {
            final Row met = met(one, other);
            return facing.of(met).flatMap(across -> laid(one, from.get(), met, across));
        } else if (to.isPresent()) {
            final Row met = met(other, one);
            return facing.of(met).flatMap(across -> laid(met, across, other, to.get()));
        }
        return Optional.empty();
    }

    /** The last row that is faced on the way from one that is to one that is not. */
    private Row met(final Row faced, final Row not) {
        double on = 0;
        double off = 1;
        for (int k = 0; k < HALVED; k++) {
            final double middle = (on + off) / 2;
            if (facing.of(faced.toward(not, middle)).isPresent()) {
                on = middle;
            } else {
                off = middle;
            }
        }
        return faced.toward(not, on);
    }

    private Optional<Padded> laid(final Row one, final Facing.Across from, final Row other, final Facing.Across to) {
        final double room = Math.min(from.gap(), to.gap());
        final String own = shared.piece().stretch().road();
        final String others = from.by().stretch().road();
        final Answer<Padding> said = furnished.padding(own, (one.s() + other.s()) / 2, room);
        final Answer<Padding> against = furnished.padding(others, from.s(), room);
        final int nearer = Integer.compare(said.from().far(), against.from().far());
        final int faster = Double.compare(furnished.speed(others), furnished.speed(own));
        final int first = nearer != 0 ? nearer : faster != 0 ? faster : own.compareTo(others);
        return first > 0 || said.value().layers().isEmpty() ? Optional.empty()
                : Optional.of(new Padded(one, from, other, to, facing.right(), said.value()));
    }
}
