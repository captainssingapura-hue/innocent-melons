package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Drawing;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Sent;
import com.example.fxsuite.vulkan.device.Standing;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Taken;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Plane;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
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
 * <p>It draws and waits: it is asked on the card's thread, while no frame is being drawn.
 */
public final class Baker {

    /** Counted up whenever what this makes of the same thing is no longer the same. */
    private static final int NUMBER = 1;
    /** How many pixels each way are drawn to a point, and how many parts each way they are drawn in. */
    private static final int PIXELS = 4;
    /** How far off a surface a ray sent from it begins, in centimetres. */
    private static final double EASED = 0.02;

    private final Card card;
    private final BakeShelf shelf;
    private final Laid laid;
    private int made;

    /** One that draws on {@code card} and keeps what it bakes on {@code shelf}. */
    public Baker(final Card card, final BakeShelf shelf) {
        this.card = card;
        this.shelf = shelf;
        this.laid = new Laid().asking(card.rays());
    }

    /** How many bakes it has made, and not found kept. */
    public int made() {
        return made;
    }

    /** What {@code order} asks, of the thing {@code thing} gives: asked for its pieces only where no bake is kept. */
    public Bake baked(final Order order, final Supplier<List<Stood>> thing) {
        final String word = order.word("baker " + NUMBER + ", " + PIXELS + " by " + PIXELS + ", " + (laid.rays()
                ? Taken.RAYS + " and " + Taken.RISING + " rays a pixel" : "no rays"));
        final Optional<Bake> kept = shelf.taken(word, order.size(), order.facts());
        if (kept.isPresent()) {
            return kept.get();
        }
        final Bake bake = drawn(order, thing.get());
        made++;
        shelf.put(word, bake);
        return bake;
    }

    /** A piece on the card, and where it stands from the middle of the view. */
    private record Sat(Stood piece, Sent sent, double[] placed) {
    }

    private Bake drawn(final Order order, final List<Stood> pieces) {
        final List<Sat> sat = new ArrayList<>();
        try {
            for (final Stood piece : pieces) {
                sat.add(new Sat(piece, card.sent(new Packed(laid.point(), piece.mesh())), new Mat4(order.view().middle()
                        .times(-1)).times(piece.stands()).columns()));
            }
            final Taking taking = new Taking(order, sat);
            final Optional<Evened> own = order.toldLater() ? Optional.of(taking.taken(Taken.What.COLOUR, true))
                    : Optional.empty();
            final Map<Taken.What, Evened> all = new EnumMap<>(Taken.What.class);
            order.facts().stream().flatMap(fact -> drawnFor(fact).stream()).forEach(what -> all.put(what, taking
                    .taken(what, false)));
            return new Composed(order, all, own).bake();
        } finally {
            sat.forEach(one -> one.sent().close());
        }
    }

    private List<Taken.What> drawnFor(final Fact fact) {
        return switch (fact) {
            case COLOUR -> List.of(Taken.What.COLOUR);
            case FACING -> List.of(Taken.What.FACING);
            case RELIEF -> List.of(Taken.What.SHAPE);
            case HORIZON -> List.of(Taken.What.SIDES, Taken.What.ENDS);
        };
    }

    /** One thing being drawn, its pieces on the card. */
    private final class Taking {

        private final Order order;
        private final List<Sat> sat;

        private Taking(final Order order, final List<Sat> sat) {
            this.order = order;
            this.sat = sat;
        }

        /** The picture of {@code what}, every piece told no colour at all where {@code untold}. */
        private Evened taken(final Taken.What what, final boolean untold) {
            final Map<Surface, Drawing> looks = new IdentityHashMap<>();
            final boolean asks = what.asks() && laid.rays();
            try (Canvas canvas = card.canvas(order.size(), order.size())) {
                sat.forEach(one -> looks.computeIfAbsent(one.piece().surface(), surface -> look(surface, what)));
                if (!asks) {
                    return parts(canvas, what, (part, drawing) -> canvas.drawn(new Vec3(0, 0, 0), part, drawing),
                            pass -> pieces(pass, looks, untold));
                }
                try (Standing standing = card.standing()) {
                    standing.stood(pass -> pieces(pass, looks, untold));
                    return parts(canvas, what, (part, drawing) -> canvas.drawn(new Vec3(0, 0, 0), part, standing,
                            drawing), pass -> pieces(pass, looks, untold));
                }
            } finally {
                looks.values().forEach(Drawing::close);
            }
        }

        private Drawing look(final Surface surface, final Taken.What what) {
            final Taken taken = new Taken(laid, surface, what, PIXELS);
            return card.drawing(laid, taken.vertex(), taken.fragment());
        }

        /** How one part is drawn: told as its frame is, by whatever draws. */
        private interface Drawer {
            void drawn(Filling frame, Consumer<Pass> drawing);
        }

        private Evened parts(final Canvas canvas, final Taken.What what, final Drawer drawer,
                             final Consumer<Pass> all) {
            final Evened evened = new Evened(order.size(), PIXELS);
            final Plane view = order.view();
            final int each = order.size() / PIXELS;
            final Taken telling = new Taken(laid, sat.getFirst().piece().surface(), what, PIXELS);
            for (int row = 0; row < PIXELS; row++) {
                for (int column = 0; column < PIXELS; column++) {
                    drawer.drawn(telling.framed(view, view.part(column, row, PIXELS), EASED, order.reach()), all);
                    evened.taken(column * each, row * each, order.size(), canvas.pixels());
                }
            }
            return evened;
        }

        /** Every piece drawn; those that only stand, only where what stands is gathered. */
        private void pieces(final Pass pass, final Map<Surface, Drawing> looks, final boolean untold) {
            for (final Sat one : sat) {
                if (one.piece().shown() || pass.gathers()) {
                    final Vec3 tint = untold ? new Vec3(0, 0, 0) : one.piece().tint();
                    pass.draw(looks.get(one.piece().surface()), one.sent(), new Filling(laid.draw())
                            .with("placed", one.placed()).with("coarsened", 1)
                            .with("tint", tint.x(), tint.y(), tint.z()).with("layer", 0));
                }
            }
        }
    }
}
