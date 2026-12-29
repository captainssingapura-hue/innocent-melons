package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.flight.Below;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Called;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Generic;

import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * A map as a base to build on: a land as it lies, and whatever has been composed on it. Its title and what is said
 * of its land; the land's natural shape, before anything is cut into it; the kinds the buildings composed on it are
 * existences of, and those buildings, each where it is asked to stand and on what groundwork; what is let in them,
 * as the map's set-up says; what stands on its land and is no building ({@code furniture}); how its peaks come by
 * their names and how high over the sea its heights begin; what is to be said besides of what lies below a flight, its
 * place on the Earth where it has one; and where a walk of it begins, across and along in metres, which way round, and
 * how high; what is laid along the land, its roads; and the course marked on it to be gone round, if there is one. To
 * build on a map, add to what is composed or laid: the land is dug for it and the scene made; to let in what is built,
 * add to what is let.
 */
public record Base(String title, String said, Relief natural, List<Generic> kinds, List<Sited.Asked> composed,
                   Lettings lettings, Furniture furniture, Called called, UnaryOperator<Below> over, String start,
                   List<Laying> laid, Optional<Course> course) {

    public Base {
        laid = List.copyOf(laid);
    }

    /** A base with no course marked on it. */
    public Base(final String title, final String said, final Relief natural, final List<Generic> kinds,
                final List<Sited.Asked> composed, final Lettings lettings, final Furniture furniture,
                final Called called, final UnaryOperator<Below> over, final String start, final List<Laying> laid) {
        this(title, said, natural, kinds, composed, lettings, furniture, called, over, start, laid, Optional.empty());
    }

    /** A base with nothing laid along its land. */
    public Base(final String title, final String said, final Relief natural, final List<Generic> kinds,
                final List<Sited.Asked> composed, final Lettings lettings, final Furniture furniture,
                final Called called, final UnaryOperator<Below> over, final String start) {
        this(title, said, natural, kinds, composed, lettings, furniture, called, over, start, List.of());
    }

    /** A base with nothing let in what is built on it. */
    public Base(final String title, final String said, final Relief natural, final List<Generic> kinds,
                final List<Sited.Asked> composed, final Called called, final UnaryOperator<Below> over,
                final String start) {
        this(title, said, natural, kinds, composed, new Lettings(), called, over, start);
    }

    /** A base with what is let in what is built on it, and nothing else standing on it. */
    public Base(final String title, final String said, final Relief natural, final List<Generic> kinds,
                final List<Sited.Asked> composed, final Lettings lettings, final Called called,
                final UnaryOperator<Below> over, final String start) {
        this(title, said, natural, kinds, composed, lettings, new Furniture(), called, over, start);
    }
}
