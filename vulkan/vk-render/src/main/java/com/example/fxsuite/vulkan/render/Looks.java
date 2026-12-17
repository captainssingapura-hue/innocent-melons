package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * The looks a place draws in, one to a surface, each made when it is first asked for and then lent to whoever draws in
 * it: making one is slow. They are this one's, and closed with it. Surfaces are told apart by which they are, so whoever
 * asks twice for a look asks with the very same surface.
 */
public final class Looks implements AutoCloseable {

    private final Card card;
    private final Laid laid;
    private final Map<Surface, Looked> all = new IdentityHashMap<>();

    /** None yet, on {@code card}, each to be laid out by {@code laid}. */
    public Looks(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
    }

    /** The look of {@code surface}. */
    public Looked of(final Surface surface) {
        return all.computeIfAbsent(surface, any -> new Looked(card, new Look(laid, any)));
    }

    @Override
    public void close() {
        all.values().forEach(Looked::close);
        all.clear();
    }
}
