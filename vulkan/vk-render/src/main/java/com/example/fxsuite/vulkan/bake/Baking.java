package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Sent;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Taken;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.view.Plane;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * One bake being made, a small step at a time ({@link #stepped}), so that whoever draws frames may give it a little of
 * each and no frame waits for all of it: each piece of the thing put on the card is a step, and each of the sixteen
 * parts of each picture drawn. Made step by step or all at once it comes to the same bytes. Its steps are taken on the
 * card's thread, between frames; what they came to is then made into a bake ({@link #bake}) on any.
 */
public final class Baking implements AutoCloseable {

    /** How many pixels each way are drawn to a point, and how many parts each way they are drawn in. */
    static final int PIXELS = 4;
    /** How far off a surface a ray sent from it begins, in centimetres. */
    private static final double EASED = 0.02;

    /** A piece on the card, and where it stands from the middle of the view. */
    private record Sat(Stood piece, Sent sent, double[] placed, Optional<Copies> copies) implements AutoCloseable {

        @Override
        public void close() {
            copies.ifPresent(Copies::close);
            sent.close();
        }
    }

    private final Order order;
    private final String word;
    private final Kiln kiln;
    private final Laid laid;
    private final Deque<Runnable> steps = new ArrayDeque<>();
    private final List<Sat> sat = new ArrayList<>();
    private final Map<Taken.What, Evened> all = new EnumMap<>(Taken.What.class);
    private Optional<Evened> own = Optional.empty();

    /** What {@code order} asks, kept as {@code word}, of {@code pieces}, drawn with {@code kiln}: nothing done yet. */
    Baking(final Order order, final String word, final List<Stood> pieces, final Kiln kiln) {
        this.order = order;
        this.word = word;
        this.kiln = kiln;
        this.laid = kiln.laid();
        final List<Taken.What> asked = order.facts().stream().flatMap(fact -> drawnFor(fact).stream()).toList();
        // each look is made in a step of its own before any is drawn with, so that no step waits for more than one
        asked.forEach(what -> pieces.forEach(piece -> steps.add(() -> kiln.look(piece.surface(), what))));
        pieces.forEach(piece -> steps.add(() -> sat.add(sent(piece))));
        if (order.toldLater()) {
            final Evened untold = new Evened(order.size(), PIXELS);
            own = Optional.of(untold);
            parts(Taken.What.COLOUR, true, untold);
        }
        if (laid.rays() && asked.stream().anyMatch(Taken.What::asks)) {
            steps.add(() -> kiln.gathering(this).stood(pass -> pieces(pass, asked.getFirst(), false)));
        }
        for (final Taken.What what : asked) {
            final Evened evened = new Evened(order.size(), PIXELS);
            all.put(what, evened);
            parts(what, false, evened);
        }
    }

    private Sat sent(final Stood piece) {
        final Sent sent = kiln.card().sent(new Packed(laid.point(), piece.mesh()));
        return new Sat(piece, sent, new Mat4(order.view().middle().times(-1)).times(piece.stands()).columns(),
                piece.copies().isEmpty() ? Optional.empty() : Optional.of(kiln.card().copies(laid, piece.copies()
                        .size()).filled(piece.copies().stream().map(copy -> new Filling(laid.copy()).with("copied", copy
                                .columns())).toList())));
    }

    private List<Taken.What> drawnFor(final Fact fact) {
        return switch (fact) {
            case COLOUR -> List.of(Taken.What.COLOUR);
            case FACING -> List.of(Taken.What.FACING);
            case RELIEF -> List.of(Taken.What.SHAPE);
            case HORIZON -> List.of(Taken.What.SIDES, Taken.What.ENDS);
        };
    }

    /** The picture of {@code what} to be drawn part by part, every piece told no colour at all where so said. */
    private void parts(final Taken.What what, final boolean untold, final Evened evened) {
        for (int row = 0; row < PIXELS; row++) {
            for (int column = 0; column < PIXELS; column++) {
                final int across = column;
                final int down = row;
                steps.add(() -> part(what, untold, evened, across, down));
            }
        }
    }

    private void part(final Taken.What what, final boolean untold, final Evened evened, final int column,
                      final int row) {
        final Plane view = order.view();
        final Canvas canvas = kiln.canvas(order.size());
        final Filling frame = new Taken(laid, sat.getFirst().piece().surface(), what, PIXELS).framed(view, view
                .part(column, row, PIXELS), EASED, order.reach());
        final Consumer<Pass> drawing = pass -> pieces(pass, what, untold);
        if (what.asks() && laid.rays()) {
            canvas.drawn(new Vec3(0, 0, 0), frame, kiln.standing(this), drawing);
        } else {
            canvas.drawn(new Vec3(0, 0, 0), frame, drawing);
        }
        final int each = order.size() / PIXELS;
        evened.taken(column * each, row * each, order.size(), canvas.pixels());
    }

    /** Every piece drawn; those that only stand, only where what stands is gathered. */
    private void pieces(final Pass pass, final Taken.What what, final boolean untold) {
        for (final Sat one : sat) {
            if (one.piece().shown() || pass.gathers()) {
                final Vec3 tint = untold ? new Vec3(0, 0, 0) : one.piece().tint();
                final Filling told = new Filling(laid.draw()).with("placed", one.placed()).with("coarsened", 1)
                        .with("tint", tint.x(), tint.y(), tint.z()).with("layer", 0);
                one.copies().ifPresentOrElse(copies -> pass.draw(kiln.look(one.piece().surface(), what), one
                        .sent(), told, copies), () -> pass.draw(kiln.look(one.piece().surface(), what), one
                                .sent(), told));
            }
        }
    }

    /**
     * One more step taken, on the card's thread while no frame is being drawn: whether any is left. After the last,
     * nothing of the thing is on the card.
     */
    public boolean stepped() {
        final Runnable step = steps.poll();
        if (step != null) {
            step.run();
        }
        if (steps.isEmpty()) {
            close();
        }
        return !steps.isEmpty();
    }

    /** What the bake is kept as. */
    String word() {
        return word;
    }

    /** What the steps came to, all of them taken. It asks nothing of the card. */
    Bake bake() {
        if (!steps.isEmpty()) {
            throw new IllegalStateException(steps.size() + " steps of the bake are not taken yet");
        }
        return new Composed(order, all, own).bake();
    }

    @Override
    public void close() {
        sat.forEach(Sat::close);
        sat.clear();
    }
}
