package melons.innocent.demos.resort;

import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Clearings;
import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Within;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * The resort's ski runs searched for while it is walked. Nothing is cleared to begin with, so its runs lie under the
 * same woods as all the hill. From the first picture on, one thread searches the open ground downward from the top
 * and another upward from the feet of its lifts, each a wave at a time and no faster than so many metres a second
 * ({@code -Dresort.search.pace=}, 30), and each tells the ground it reaches to be cleared: the woods are then made
 * again without the trees that stood there, so whoever walks the hill watches its runs open. What both have reached
 * can be skied from the top to a lift.
 */
public final class ResortSearch implements Besides {

    private final ResortSought sought;
    private final Open open;
    private final Clearings clearings;
    private final double pace = Double.parseDouble(System.getProperty("resort.search.pace", "30"));
    private final byte[] reached;
    private final AtomicInteger both = new AtomicInteger();
    private final AtomicInteger[] gone = {new AtomicInteger(), new AtomicInteger()};
    private final int[] waves = new int[2];
    private boolean begun;
    private volatile double top;

    public ResortSearch(final ResortSought sought) {
        this.sought = sought;
        this.open = sought.open();
        this.clearings = new Clearings(open.west() * 100, open.south() * 100, open.side() * 100, open.columns(),
                open.rows());
        this.reached = new byte[open.columns() * open.rows()];
    }

    /** The ground it has cleared so far. */
    public Clearings clearings() {
        return clearings;
    }

    @Override
    public Changes into(final Changes changes) {
        return changes;
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        return new Within(around) {

            @Override
            public void loaded(final Camera camera) {
                super.loaded(camera);
                ResortSearch.this.started();
            }

            @Override
            public String said() {
                return super.said() + ResortSearch.this.said();
            }
        };
    }

    /** Both searches begun, each on a thread of its own, if they are not yet. */
    public synchronized void started() {
        if (!begun) {
            begun = true;
            // the land's heights are asked by one thread at a time, so both ways are worked out before either goes
            final Thread first = new Thread(() -> {
                top = sought.top();
                final List<int[]> down = sought.down();
                final List<int[]> up = sought.up();
                searching(0, "the runs searched for downward", down);
                searching(1, "the runs searched for upward", up);
            }, "the runs searched for");
            first.setDaemon(true);
            first.start();
        }
    }

    private void searching(final int which, final String called, final List<int[]> all) {
        waves[which] = all.size();
        final Thread thread = new Thread(() -> {
            final long each = Math.round(1_000 * sought.step() / pace);
            for (final int[] wave : all) {
                clearings.cleared(wave);
                marked(which, wave);
                gone[which].incrementAndGet();
                try {
                    Thread.sleep(each);
                } catch (final InterruptedException stopped) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, called);
        thread.setDaemon(true);
        thread.start();
    }

    private synchronized void marked(final int which, final int[] wave) {
        for (final int tile : wave) {
            reached[tile] |= (byte) (1 << which);
            if (reached[tile] == 3) {
                both.incrementAndGet();
            }
        }
    }

    /** Whether both searches have gone as far as they go. */
    public boolean done() {
        return begun && waves[0] > 0 && waves[1] > 0 && gone[0].get() >= waves[0] && gone[1].get() >= waves[1];
    }

    /** How much ground both searches have reached, in square metres. */
    public double skiable() {
        return both.get() * open.side() * open.side();
    }

    private String said() {
        return String.format(Locale.ENGLISH, "%nski runs searched for: downward from %.0f m wave %d of %d, upward"
                + " from the lifts' feet wave %d of %d; %.1f ha cleared, %.1f ha reached both ways%s", top,
                gone[0].get(), waves[0], gone[1].get(), waves[1], clearings.squareMetres() / 10_000, skiable()
                        / 10_000, done() ? "; done" : "");
    }
}
