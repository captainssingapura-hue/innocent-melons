package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Taken;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Takes pictures of a thing's finest form for a simpler one to wear: a pure function of what is asked ({@link Order}).
 * The thing is drawn on the card straight on, through looks made for it that each say one fact of it and nothing of any
 * light ({@link Taken}); four pixels each way to a point of the pictures, evened, in sixteen parts one after another so
 * that no one drawing is long; and read back. The same thing asked for again comes to the same bytes on the same card.
 *
 * <p>What was baked is kept ({@link BakeShelf}) and taken from there when it is asked for again, by a word made of all
 * that made it, this baker's own number among it; so the thing itself is not even made then.
 *
 * <p>Asked for a bake at once ({@link #baked}), it draws and waits: on the card's thread, while no frame is being
 * drawn. Or it is asked what is kept ({@link #kept}), on any thread; begins what is not ({@link #begun}), whose steps
 * are taken between frames, a few to each; and makes a bake of what they came to and keeps it ({@link #done}), on any
 * thread again.
 */
public final class Baker {

    /** Counted up whenever what this makes of the same thing is no longer the same. */
    private static final int NUMBER = 1;

    private final Card card;
    private final BakeShelf shelf;
    private final boolean rays;
    private final AtomicInteger made = new AtomicInteger();

    /** One that draws on {@code card} and keeps what it bakes on {@code shelf}. */
    public Baker(final Card card, final BakeShelf shelf) {
        this.card = card;
        this.shelf = shelf;
        this.rays = card.rays();
    }

    /** How many bakes it has made, and not found kept. */
    public int made() {
        return made.get();
    }

    private String word(final Order order) {
        return order.word("baker " + NUMBER + ", " + Baking.PIXELS + " by " + Baking.PIXELS + ", " + (rays ? Taken.RAYS
                + " and " + Taken.RISING + " rays a pixel" : "no rays"));
    }

    /** What {@code order} asks, of the thing {@code thing} gives: asked for its pieces only where no bake is kept. */
    public Bake baked(final Order order, final Supplier<List<Stood>> thing) {
        final Optional<Bake> kept = kept(order);
        if (kept.isPresent()) {
            return kept.get();
        }
        try (Kiln kiln = new Kiln(card); Baking baking = begun(order, thing.get(), kiln)) {
            boolean more = true;
            while (more) {
                more = baking.stepped();
            }
            return done(baking);
        }
    }

    /** What is kept of what {@code order} asks; none, where it is to be baked. */
    public Optional<Bake> kept(final Order order) {
        return shelf.taken(word(order), order.width(), order.height(), order.facts());
    }

    /** What {@code order} asks, of a thing of {@code pieces}, to be made step by step with what {@code kiln} keeps. */
    public Baking begun(final Order order, final List<Stood> pieces, final Kiln kiln) {
        return new Baking(order, word(order), pieces, kiln);
    }

    /** The bake that {@code baking}, every step of it taken, comes to; kept from now on. */
    public Bake done(final Baking baking) {
        final Bake bake = baking.bake();
        made.incrementAndGet();
        shelf.put(baking.word(), bake);
        return bake;
    }
}
