package melons.innocent.demos.leaves;

import melons.innocent.grounds.kept.KeptLeaves;
import melons.innocent.grounds.kept.WholeCentimetres;
import melons.innocent.grounds.leaves.LandLeaves;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * One land's leaves gathered, kept, and read again to see that they are what was gathered. Where less is known of it
 * than is kept already, most likely because something that was fetched is not there any more, what is kept stays. What
 * is kept and cannot be read, being damaged or of an older form, is made again.
 *
 * @param kept where they are kept
 */
record Filling(KeptLeaves kept) {

    /** What came of it, in a line; refused, where nothing new was kept. */
    String filled(final Supplier<LandLeaves> gathered) {
        final LandLeaves leaves = new WholeCentimetres(gathered.get()).leaves();
        final String name = leaves.extent().name();
        final Known known = new Known(leaves);
        final Optional<LandLeaves> before = before(name);
        final List<String> lost = before.map(Known::new).map(known::lostSince).orElse(List.of());
        if (!lost.isEmpty()) {
            throw new IllegalStateException(name + " stays as it is kept, since nothing is known any more of " + String
                    .join(", ", lost) + "; where that is meant, delete " + kept.of(name) + " first");
        }
        if (before.isPresent() && before.get().equals(leaves)) {
            return name + ": as it was kept";
        }
        kept.keep(leaves);
        if (!kept.leaves(name).equals(leaves)) {
            throw new IllegalStateException(name + " is not read as it was written, in " + kept.of(name));
        }
        return name + ": " + String.join(", ", known.names());
    }

    private Optional<LandLeaves> before(final String name) {
        try {
            return kept.had(name) ? Optional.of(kept.leaves(name)) : Optional.empty();
        } catch (final IllegalArgumentException notRead) {
            return Optional.empty();
        }
    }
}
