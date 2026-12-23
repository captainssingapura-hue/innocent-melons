package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Drawing;
import com.example.fxsuite.vulkan.device.Standing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Shader;
import com.example.fxsuite.vulkan.shade.Taken;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * What a baker draws with on the card, kept from one bake to the next: the looks made for baking, each built the first
 * time it is wanted and one for every surface that comes to the same words; the picture drawn on, one to each size; and
 * what stands for the rays that are asked, which is one bake's at a time. So of many bakes of things of the same
 * surfaces only the first waits for its looks. Closed, it is gone from the card.
 */
public final class Kiln implements AutoCloseable {

    /** What is drawn, and the words of the look it is drawn with. */
    private record Worded(Taken.What what, Shader vertex, Shader fragment) {
    }

    private record Shape(int width, int height) {
    }

    private final Card card;
    private final Laid laid;
    private final Map<Surface, Map<Taken.What, Drawing>> found = new IdentityHashMap<>();
    private final Map<Worded, Drawing> looks = new HashMap<>();
    private final Map<Shape, Canvas> canvases = new HashMap<>();
    private Standing standing;
    /** Whose things stand for rays now. */
    private Object gathered;

    public Kiln(final Card card) {
        this.card = card;
        this.laid = new Laid().asking(card.rays());
    }

    Card card() {
        return card;
    }

    Laid laid() {
        return laid;
    }

    /** The look {@code surface} is drawn with to say {@code what} of it. */
    Drawing look(final Surface surface, final Taken.What what) {
        return found.computeIfAbsent(surface, any -> new EnumMap<>(Taken.What.class)).computeIfAbsent(what, any -> {
            final Taken taken = new Taken(laid, surface, what, Baking.PIXELS);
            return looks.computeIfAbsent(new Worded(what, taken.vertex(), taken.fragment()), words -> card.drawing(laid,
                    words.vertex(), words.fragment()));
        });
    }

    /**
     * The looks {@code surface} is drawn with built now, all of them: for whoever would rather wait for them before
     * anything is drawn than as the first thing of it is baked.
     */
    public void warmed(final Surface surface) {
        for (final Taken.What what : Taken.What.values()) {
            look(surface, what);
        }
    }

    /** The picture drawn on for bakes {@code width} points across and {@code height} down. */
    Canvas canvas(final int width, final int height) {
        return canvases.computeIfAbsent(new Shape(width, height), each -> card.canvas(each.width(), each.height()));
    }

    /** What {@code of} is to have stand for its rays, to be gathered now; only where the card answers any. */
    Standing gathering(final Object of) {
        if (standing == null) {
            standing = card.standing();
        }
        gathered = of;
        return standing;
    }

    /** What stands for the rays of {@code of}: refused, where another has gathered its own since. */
    Standing standing(final Object of) {
        if (gathered != of) {
            throw new IllegalStateException("one bake at a time is made with what is kept for all of them");
        }
        return standing;
    }

    @Override
    public void close() {
        if (standing != null) {
            standing.close();
            standing = null;
        }
        canvases.values().forEach(Canvas::close);
        canvases.clear();
        looks.values().forEach(Drawing::close);
        looks.clear();
        found.clear();
    }
}
