package melons.innocent.demos.leaves;

import melons.innocent.grounds.kept.KeptLeaves;
import melons.innocent.grounds.leaves.LandLeaves;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Fills the leaves of the lands named, or of every one, and says of each what is known of it. A land that fails is
 * passed over, and stays as it was kept.
 */
public final class FillLeaves {

    public static void main(final String[] args) {
        if (!new FillLeaves().filled(List.of(args))) {
            System.exit(1);
        }
    }

    /** Whether all of them were. */
    private boolean filled(final List<String> asked) {
        final Map<String, Supplier<LandLeaves>> lands = new RealLands().all();
        final List<String> none = asked.stream().filter(name -> !lands.containsKey(name)).toList();
        if (!none.isEmpty()) {
            System.err.println("there is no land " + none + ", but " + lands.keySet());
            return false;
        }
        final Filling filling = new Filling(new KeptLeaves());
        boolean all = true;
        for (final String name : asked.isEmpty() ? lands.keySet() : asked) {
            try {
                final long began = System.nanoTime();
                final String said = filling.filled(lands.get(name));
                System.out.printf("%s (%.1f s)%n", said, (System.nanoTime() - began) / 1e9);
            } catch (final IllegalStateException | IllegalArgumentException | UncheckedIOException failed) {
                System.err.println(name + " was not filled: " + failed.getMessage());
                all = false;
            }
        }
        return all;
    }
}
