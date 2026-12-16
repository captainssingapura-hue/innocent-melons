package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;

import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Keeps what is beneath each place true as things come and go: the law that a thing's box with all that is attached to
 * it holds all of that, at every moment. A change is taken up from where it was made, and no further than it makes a
 * difference.
 *
 * @param known the things, and what is kept beneath each place, which this changes
 */
record Beneath(Known known) {

    /** The thing called {@code name} is attached at {@code path}, newly or otherwise than it was. */
    void has(final Path path, final String name) {
        final SortedSet<String> things = things(path);
        things.add(name);
        work(path, things, parts(path));
    }

    /** The thing called {@code name} is no longer attached at {@code path}. */
    void lost(final Path path, final String name) {
        final SortedSet<String> things = things(path);
        things.remove(name);
        work(path, things, parts(path));
    }

    /** The thing called {@code name} stands in the world itself, newly or otherwise than it did. */
    void root(final String name) {
        known.roots().has(name, known.thing(name).attached().stands().outward(known.full(new Path(name))));
    }

    /** What is at {@code path} is in another state, so what is attached to a part of it may be elsewhere. */
    void otherwise(final Path path) {
        if (known.unders().containsKey(path)) {
            work(path, things(path), parts(path));
        }
    }

    private SortedSet<String> things(final Path path) {
        return new TreeSet<>(Optional.ofNullable(known.unders().get(path)).map(Under::things).orElse(new TreeSet<>()));
    }

    private SortedSet<String> parts(final Path path) {
        return new TreeSet<>(Optional.ofNullable(known.unders().get(path)).map(Under::parts).orElse(new TreeSet<>()));
    }

    private void work(final Path path, final SortedSet<String> things, final SortedSet<String> parts) {
        final Umbrella umbrella = known.umbrella(path);
        final Optional<Bounds> round = Stream.concat(
                things.stream().map(name -> known.thing(name).attached().stands().outward(known.full(new Path(name)))),
                parts.stream().map(name -> umbrella.part(name).stands().outward(known.full(path.down(name)))))
                .reduce(Bounds::and);
        final Optional<Under> is = round.map(box -> new Under(things, parts, box));
        final Optional<Under> was = Optional.ofNullable(known.unders().remove(path));
        is.ifPresent(under -> known.unders().put(path, under));
        if (is.equals(was)) {
            return;
        }
        path.up().ifPresentOrElse(whole -> {
            final SortedSet<String> others = parts(whole);
            if (is.isPresent()) {
                others.add(path.parts().getLast());
            } else {
                others.remove(path.parts().getLast());
            }
            work(whole, things(whole), others);
        }, () -> known.thing(path.thing()).attached().parent().ifPresentOrElse(
                parent -> work(parent, things(parent), parts(parent)), () -> root(path.thing())));
    }
}
