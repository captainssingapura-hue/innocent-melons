package melons.innocent.grounds.views;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Covers one oblong of ground once with a few large views and keeps them: {@code -Dcover.box=south,west,north,east}
 * in degrees and {@code -Dcover.zoom=} (18 unless said). A view already kept is not fetched again. It is run by hand
 * for a place being worked on, and says each view's file and where its middle is.
 */
public final class CoverFetch {

    private CoverFetch() {
    }

    public static void main(final String[] args) throws IOException, InterruptedException {
        final List<String> box = new Commas(System.getProperty("cover.box", "")).parts();
        if (box.size() != 4) {
            throw new IllegalArgumentException("say the oblong: -Dcover.box=south,west,north,east");
        }
        final Covering covering = new Covering(Double.parseDouble(box.get(0).trim()),
                Double.parseDouble(box.get(1).trim()), Double.parseDouble(box.get(2).trim()),
                Double.parseDouble(box.get(3).trim()), Integer.getInteger(
                "cover.zoom", 18));
        final List<MapView> views = covering.views();
        final Views kept = new Views();
        System.out.println(views.size() + " views of " + covering.wide() + " by " + covering.high() + " points");
        for (final MapView view : views) {
            final boolean had = kept.had(view, covering.wide(), covering.high());
            final Path file = kept.of(view, covering.wide(), covering.high());
            System.out.println((had ? "kept already  " : "fetched  ") + view.north() + " " + view.east() + "  "
                    + file);
        }
    }
}
