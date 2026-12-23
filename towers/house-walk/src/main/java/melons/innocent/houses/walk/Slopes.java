package melons.innocent.houses.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pictures;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Baked;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.term.Upon;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The bakes of several roofs' slopes on the card, one to each slope that is laid otherwise than the rest: a stack of
 * their pictures, and the one look every sheet that wears any of them is drawn with, told which are its own and the
 * colour of its clay. Baked, or found kept, as this is made. Closed, they are gone from the card.
 */
final class Slopes implements AutoCloseable {

    /** A slope's bake, and which layer of the stack is its first. */
    record Kept(Bake bake, int layer) {
    }

    private final Map<Slope, Kept> all = new LinkedHashMap<>();
    private final int made;
    private final double seconds;
    private Pictures stack;
    private Looked look;

    /** Each of {@code slopes} baked in pictures {@code size} points each way, its looks laid out as {@code laid}. */
    Slopes(final Card card, final Laid laid, final List<Slope> slopes, final int size) {
        final long began = System.nanoTime();
        final List<Slope> each = slopes.stream().distinct().toList();
        final int facts = Fact.values().length;
        try {
            final Baker baker = new Baker(card, new BakeShelf());
            stack = card.pictures(size, facts * each.size());
            for (final Slope slope : each) {
                final Kept kept = new Kept(baker.baked(slope.order(size), slope::pieces), facts * all.size());
                kept.bake().put(stack, kept.layer());
                all.put(slope, kept);
            }
            made = baker.made();
            look = new Looked(card, new Look(laid.picturing(true), worn()), all.values().iterator().next().bake()
                    .afar());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
        seconds = (System.nanoTime() - began) / 1e9;
    }

    /**
     * What a sheet is of: the tiles' own colour in the clay it is told, facing as they do on whichever slope of
     * whichever house it lies, and as shaded from the open sky as they are, and from
     * the sun by one another. Matt, as they are: so from far off, where
     * its picture is read as the mean of many ways, it has as much less sun as that mean is short of one.
     */
    private Surface worn() {
        final Point at = new Seen().at();
        final Baked baked = new Baked(List.of(Fact.values()), at.across(), at.up());
        final Upon upon = new Upon();
        return new Surface(baked.told(new Tint().colour()), List.of(), new Colour(0, 0, 0), 1)
                .facing(upon.facing(baked.facing())).shaded(baked.share(Share.SHADE), baked.facing().length()
                        .least(new Real(1)).times(baked.sunned(upon)));
    }

    /** How many slopes are baked, one to each that is laid otherwise than the rest. */
    int count() {
        return all.size();
    }

    Kept of(final Slope slope) {
        return all.get(slope);
    }

    Pictures stack() {
        return stack;
    }

    Looked look() {
        return look;
    }

    /** In a few words, what they are and how they came. */
    String said() {
        return String.format(Locale.ENGLISH, "%d slopes baked, %d of them now and the rest kept, %d points"
                + " each way, in %.2f s", all.size(), made, stack.size(), seconds);
    }

    @Override
    public void close() {
        if (look != null) {
            look.close();
        }
        if (stack != null) {
            stack.close();
        }
    }
}
