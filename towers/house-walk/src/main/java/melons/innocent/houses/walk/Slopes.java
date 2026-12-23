package melons.innocent.houses.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.device.Card;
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
import java.util.OptionalInt;

/**
 * The bakes of several roofs' slopes, one to each slope that is laid otherwise than the rest, and the one look every
 * sheet that wears any of them is drawn with, told which is its own and the colour of its clay. Baked, or found kept,
 * as this is made; and each has its picture on the card while there is room for it among all the baked pictures of the
 * place ({@link Gallery}), the nearest roof's first. Closed, they are gone from the card.
 */
final class Slopes implements AutoCloseable {

    /** A slope's bake, and where its picture is on the card. */
    private record Kept(Bake bake, Gallery.Room room) {
    }

    private final Map<Slope, Kept> all = new LinkedHashMap<>();
    private final int made;
    private final double seconds;
    private final int size;
    private final Gallery gallery;
    private Looked look;

    /**
     * Each of {@code slopes} baked in pictures {@code size} points across, its look laid out as {@code laid}; to be on
     * the card among those of {@code gallery}.
     */
    Slopes(final Card card, final Laid laid, final List<Slope> slopes, final int size, final Gallery gallery) {
        this.size = size;
        this.gallery = gallery;
        final long began = System.nanoTime();
        final List<Slope> each = slopes.stream().distinct().toList();
        try {
            final Baker baker = new Baker(card, new BakeShelf());
            for (final Slope slope : each) {
                final Bake bake = baker.baked(slope.order(size), slope::pieces);
                all.put(slope, new Kept(bake, gallery.room(bake.width(), bake.height(), bake.facts().size())));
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

    Bake of(final Slope slope) {
        return all.get(slope).bake();
    }

    /**
     * Each slope's picture asked for as much as the nearest roof that would wear it is near, as {@code nearest} says,
     * or not at all where none is said; and put on the card where there is room.
     */
    void wanted(final Map<Slope, Double> nearest) {
        all.forEach((slope, kept) -> {
            if (nearest.containsKey(slope)) {
                kept.room().wanted(nearest.get(slope));
            } else {
                kept.room().unwanted();
            }
        });
        for (final Kept kept : all.values()) {
            if (kept.room().granted() && kept.room().print().isEmpty()) {
                kept.room().put(kept.bake().worn());
            }
        }
    }

    /** The place of a slope's picture in the card's list: none, where there is no room for it and it is not there. */
    OptionalInt place(final Slope slope) {
        return all.get(slope).room().print().map(print -> OptionalInt.of(print.place())).orElse(OptionalInt.empty());
    }

    Looked look() {
        return look;
    }

    /** In a few words, what they are and how they came. */
    String said() {
        return String.format(Locale.ENGLISH, "%d slopes baked, %d of them now and the rest kept, %d points"
                + " across, in %.2f s", all.size(), made, size, seconds);
    }

    @Override
    public void close() {
        if (look != null) {
            look.close();
        }
        all.values().forEach(kept -> gallery.left(kept.room()));
        all.clear();
    }
}
