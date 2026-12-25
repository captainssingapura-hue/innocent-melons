package melons.innocent.grounds.views;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The views that have been fetched, kept outside the repository: in {@code ~/.innocent-melons/views/web-map} unless
 * {@code -Dviews.cache=} says another folder. A view is fetched once, when it is asked for and not there; one at a
 * time, and no sooner than a few seconds after the one before. Nothing here asks for more than the one view it is
 * told; a place is covered by a few large views only when somebody runs {@link CoverFetch} for it. Each picture has
 * the map's own credit line in it, as it was shown.
 */
public final class Views {

    /** The least time from one fetch to the next, in milliseconds. */
    private static final long BETWEEN = 4_000;
    private final Path cache = Path.of(System.getProperty("views.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "views", "web-map").toString()));
    private long fetched;

    /** Where a large view's picture is kept: one so many points wide and high. */
    public Path file(final MapView view, final int wide, final int high) {
        return cache.resolve(view.kept().replace(".png", "_" + wide + "x" + high + ".png"));
    }

    /** Whether a large view has been fetched already. */
    public boolean had(final MapView view, final int wide, final int high) {
        return Files.isRegularFile(file(view, wide, high));
    }

    /**
     * A large view's picture, fetched now if it has not been: asked of a window a little larger than the picture, the
     * browser keeping some of it for itself, and left longer to draw, there being more of it.
     */
    public synchronized Path of(final MapView view, final int wide, final int high) throws IOException,
            InterruptedException {
        if (!had(view, wide, high)) {
            final long since = System.currentTimeMillis() - fetched;
            if (since < BETWEEN) {
                Thread.sleep(BETWEEN - since);
            }
            Files.createDirectories(cache.resolve("profile"));
            Files.write(file(view, wide, high), new Headless(wide + 22, high + 98, 25_000).pictured(view.address(),
                    cache.resolve("profile")));
            fetched = System.currentTimeMillis();
        }
        return file(view, wide, high);
    }

    /** Where a view's picture is kept. */
    public Path file(final MapView view) {
        return cache.resolve(view.kept());
    }

    /** Whether it has been fetched already. */
    public boolean had(final MapView view) {
        return Files.isRegularFile(file(view));
    }

    /** The view's picture, fetched now if it has not been: the file it is kept in. */
    public synchronized Path of(final MapView view) throws IOException, InterruptedException {
        if (!had(view)) {
            final long since = System.currentTimeMillis() - fetched;
            if (since < BETWEEN) {
                Thread.sleep(BETWEEN - since);
            }
            Files.createDirectories(cache.resolve("profile"));
            Files.write(file(view), new Headless().pictured(view.address(), cache.resolve("profile")));
            fetched = System.currentTimeMillis();
        }
        return file(view);
    }
}
