package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import melons.innocent.core.faces.Cover;
import melons.innocent.grounds.core.Ground;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * How a land's ground is coloured far off: from one picture of all of it ({@link GroundPainted}), in place of one
 * ground to each patch, where a patch is larger than the picture's points; the window's list says which. The picture
 * is worked out on other threads the first time it is wanted, and again when the land is covered otherwise; until it
 * is there, the ground is drawn patch by patch, or by the picture before.
 *
 * <p>Each ground has a look of its own still, though all wear the one picture: what a ray that meets distant land is
 * answered by is one colour to a look, and so it stays the colour of the ground it met.
 */
final class FarGround implements AutoCloseable {

    /** A block wears the picture where its patches are so many times as wide as the picture's points are apart. */
    private static final double WIDER = 1.5;
    private static final int THREADS = 4;
    private static final double MEGABYTE = 1 << 20;

    private final Card card;
    private final Laid laid;
    private final Dial dial;
    private final ExecutorService workers = Executors.newFixedThreadPool(THREADS, task -> {
        final Thread thread = new Thread(task, "a land's ground far off");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<Cover, Looked> looks = new HashMap<>();
    private Optional<Stacked> painted = Optional.empty();
    private Optional<CompletableFuture<Layers>> painting = Optional.empty();
    private Optional<Print> print = Optional.empty();
    private long began;
    private double took;

    /**
     * That of {@code land}: blended to begin with where the land's shape is had from elsewhere, as a real place's is,
     * and patch by patch where it is made up; or as {@code -Dland.far=blended} or {@code patches} says.
     */
    FarGround(final Card card, final Laid laid, final Stacked land) {
        this.card = card;
        this.laid = laid.picturing(true);
        this.dial = new Dial("Ground far off", List.of("one ground to a patch", "blended, from one picture"),
                "blended".equals(System.getProperty("land.far", land.relief().heights().isPresent() ? "blended"
                        : "patches")) ? 1 : 0);
    }

    /** Its list in the window. */
    Dial dial() {
        return dial;
    }

    /**
     * Has its picture of {@code land} worked out if it is wanted and is of another, and on the card once it is done;
     * and says whether distant land is to be drawn by it now. On the card's thread.
     */
    boolean tended(final Stacked land) {
        if (dial.step() == 0) {
            return false;
        }
        if (painting.isPresent() && painting.get().isDone()) {
            print.ifPresent(Print::close);
            print = Optional.of(card.print(painting.get().join()));
            painting = Optional.empty();
            took = (System.nanoTime() - began) / 1e9;
        }
        if (painting.isEmpty() && painted.filter(land::equals).isEmpty()) {
            looked(land);
            began = System.nanoTime();
            painting = Optional.of(new GroundPainted(land.relief()).painted(workers));
            painted = Optional.of(land);
        }
        return print.isPresent();
    }

    /** Whether its picture is still being worked out. */
    boolean busy() {
        return painting.isPresent();
    }

    /** Whether a block, whose patches of {@code land} are {@code apart} wide, wears the picture. */
    boolean wears(final Stacked land, final double apart) {
        return apart >= WIDER * new GroundPainted(land.relief()).step();
    }

    /** What far ground of {@code cover} is drawn in; there once the picture has been asked for. */
    Looked look(final Cover cover) {
        return looks.get(cover);
    }

    /** Which of the card's pictures the land wears far off; nothing, where it has none. On the card's thread. */
    int worn() {
        return print.map(Print::place).orElse(0);
    }

    /** A look for each ground, asked of the card once, before any block is worked out that wants one. */
    private void looked(final Stacked land) {
        if (looks.isEmpty()) {
            final GroundShades shades = new GroundShades(new GroundPainted(land.relief()).step());
            final Surface surface = new Surface(new Pictured(0, new Seen().at().across(), new Seen().at().up())
                    .colour(), List.of(), new Colour(0, 0, 0), 1);
            for (final Ground ground : Ground.values()) {
                if (ground != Ground.NOTHING) {
                    looks.computeIfAbsent(ground.cover(), cover -> new Looked(card, new Look(laid, surface),
                            new Layers(1, List.of(new int[] {shades.plain(ground)}))));
                }
            }
        }
    }

    /** What its picture is, for what is said of the land. */
    String said() {
        return print.map(one -> String.format(Locale.ENGLISH, "; far off its ground is one picture, %d by %d points,"
                + " %.0f MB, there after %.1f s", one.width(), one.height(), one.width() * 4.0 * one.height() * 4 / 3
                / MEGABYTE, took)).orElse("");
    }

    @Override
    public void close() {
        workers.shutdownNow();
        print.ifPresent(Print::close);
        print = Optional.empty();
        looks.values().forEach(Looked::close);
        looks.clear();
    }
}
