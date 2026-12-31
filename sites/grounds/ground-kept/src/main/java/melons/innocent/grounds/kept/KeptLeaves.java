package melons.innocent.grounds.kept;

import melons.innocent.grounds.leaves.LandLeaves;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The leaves of lands kept on this computer, each land's in a folder of its own: a text, and the grids it speaks of.
 * All of it is made from what was fetched and from what is written in the project, and can be thrown away and made
 * again.
 *
 * @param folder where the lands' folders are
 */
public record KeptLeaves(Path folder) {

    private static final String TEXT = "land.txt";
    /** Far more than the text of any land, so that no other file is read whole. */
    private static final long LONGEST = 64L << 20;

    /** Those in the folder {@code -Dleaves.cache=} says, or in the user's home. */
    public KeptLeaves() {
        this(Path.of(System.getProperty("leaves.cache", Path.of(System.getProperty("user.home"), ".innocent-melons",
                "leaves").toString())));
    }

    /** Where a land's are. */
    public Path of(final String land) {
        final String called = land.chars().mapToObj(one -> Character.isLetterOrDigit(one) ? Character.toString(Character
                .toLowerCase(one)) : "-").collect(Collectors.joining());
        if (called.isEmpty()) {
            throw new IllegalArgumentException("a land that is kept has a name");
        }
        return folder.resolve(called);
    }

    /** Whether those of a land are kept. */
    public boolean had(final String land) {
        return Files.isRegularFile(of(land).resolve(TEXT));
    }

    /**
     * Keeps what is known of a land, in place of what was. Its grids are written before the text that speaks of them,
     * and those of before go after it: so whoever reads at the time has the one or the other, and never some of both.
     */
    public void keep(final LandLeaves leaves) {
        final Path own = of(leaves.extent().name());
        try {
            Files.createDirectories(own);
            final Set<String> spoken = new HashSet<>();
            final GridFolder grids = new GridFolder(own);
            final String text = new AsText(leaves, new Noted(grids, spoken)).text();
            final Path part = Files.createTempFile(own, "land", ".part");
            Files.writeString(part, text);
            Files.move(part, own.resolve(TEXT), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            grids.keepOnly(spoken);
        } catch (final IOException failed) {
            throw new UncheckedIOException("the leaves could not be kept in " + own, failed);
        }
    }

    /** What is known of a land; refused, where it is not kept or not to be read. */
    public LandLeaves leaves(final String land) {
        final Path text = of(land).resolve(TEXT);
        try {
            if (!had(land) || Files.size(text) > LONGEST) {
                throw new IllegalArgumentException("no leaves are kept in " + text);
            }
            final LandLeaves leaves = new FromText(Files.readString(text), new GridFolder(of(land))).leaves();
            if (!leaves.extent().name().equals(land)) {
                throw new IllegalArgumentException(text + " is of " + leaves.extent().name() + " and not of " + land);
            }
            return leaves;
        } catch (final IOException failed) {
            throw new UncheckedIOException(text + " could not be read", failed);
        }
    }

    /** Grids that are put away while it is noted which they are. */
    private record Noted(Grids grids, Set<String> spoken) implements Grids {

        @Override
        public String put(final byte[] bytes) {
            final String fingerprint = grids.put(bytes);
            spoken.add(fingerprint);
            return fingerprint;
        }

        @Override
        public byte[] of(final String fingerprint, final int length) {
            return grids.of(fingerprint, length);
        }
    }
}
