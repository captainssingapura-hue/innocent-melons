package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * Somewhere the avatar walks, to look at what stands there: what is in the avatar's way, as the engine's simulation
 * knows it; and what is drawn of the place each frame, on the flat ground every place has. What is in the way and
 * what is drawn are to come from the one description of what stands there, so the avatar never walks through what
 * is seen, nor into what is not. Closed, what it put on the card is gone from it.
 */
public interface Place extends AutoCloseable {

    /** What is in the avatar's way. */
    Obstacles inTheWay();

    /**
     * Whether it stands on the flat ground every walk has, level at nothing: yes, but for a place that brings its own
     * land, which the flat ground would cut through.
     */
    default boolean onTheFlat() {
        return true;
    }

    /**
     * The part of being readied for {@code camera} that reads or changes anything the run's steps do, taken while the
     * run is held still: all of it, unless a place says otherwise. A place that says so has it as short as it can, and
     * takes the rest in being {@link #loaded}; whoever readies it with nothing stepping beside asks for the whole.
     */
    default void begun(final Camera camera) {
        readied(camera);
    }

    /**
     * The rest of being readied, after {@link #begun}: what is worked out for the card and put there from what no step
     * changes, taken with the run let go where the place is drawn {@link #apart}, so that a slow piece of it holds up
     * no step. Nothing, unless a place says otherwise.
     */
    default void loaded(final Camera camera) {
    }

    /**
     * Made ready for a frame seen by {@code camera}, before any of it is drawn: what is to be put on the card, or
     * taken off it, for that view, while nothing is being drawn. Most places stand as they are, and do nothing here.
     */
    default void readied(final Camera camera) {
    }

    /**
     * Its figures that may be set while it is walked, each shown as a slider in the walk's window and read by the
     * place as it readies a frame: none, of most.
     */
    default List<Dial> dials() {
        return List.of();
    }

    /**
     * Told how whoever looks at it is moving, as the core engine detects it, before it is readied for a frame: for
     * a place that draws by how sharply a thing can be seen. Nothing is done with it, by most.
     */
    default void moving(final Motion observer) {
    }

    /**
     * What is in the way now, where that has changed since it was last asked: for a place that goes on further than
     * can be said at once, which says what is in the way round wherever it was last readied for. Asked after each
     * readying; nothing, for a place whose obstacles never change, as most do not.
     */
    default Optional<Obstacles> rearranged() {
        return Optional.empty();
    }

    /**
     * Whether, readied for the last view, everything to be drawn of it is on the card: yes, for a place put on the
     * card whole when it is made; a place that streams onto it as the eye moves says no till it has caught up. A film
     * waits for it before each frame, so no frame shows land not yet come.
     */
    default boolean settled() {
        return true;
    }

    /**
     * The lights said by what stands there, each where it stands in the world: what lights what is near it, where
     * brightness is true. The same list, kept, until what stands there changes; none, unless it says.
     */
    default List<Lamp> lights() {
        return List.of();
    }

    /**
     * What it lays over the finished picture, drawn by {@code pass} as {@code camera} sees it: aids to whoever looks,
     * which are not of the world (a sign over a peak, the edges of a box being inspected, a light over a thing at
     * hand). It is asked for once the picture is finished and brought to the screen, after everything of the world is
     * drawn and before the walk's own lines and letters: what is drawn here is in the screen's own colours, hidden by
     * what of the scene stands nearer, and is never lit, measured, mirrored, gathered for rays or drawn into the sun's
     * picture. Most places lay nothing over, and draw nothing here.
     */
    default void laidOver(final Pass pass, final Camera camera) {
    }

    /**
     * Whether it is drawn ({@code drawn}, {@code seenThrough}, {@code laidOver}, its lights) only from what it made
     * as it was readied, or what no step of the run changes: so that a picture may draw it while the run steps on.
     * Of most, not: a place whose run is stepped beside is then drawn while the run is held still. It is readied, told
     * how its observer moves, asked what is in the way and what it has to say always with the run held still.
     */
    default boolean apart() {
        return false;
    }

    /** What the place has to say of what it holds on the card, in a line or two: nothing, unless it says. */
    default String said() {
        return "";
    }

    /** What stands there, drawn by {@code pass} as {@code camera} sees it: all of it that hides what is behind it. */
    void drawn(Pass pass, Camera camera);

    /**
     * What stands there that is seen through, as glass is, drawn by {@code pass} as {@code camera} sees it. It is
     * asked for after everything else of a frame is drawn, the avatar too, since what is seen through is laid over
     * what is behind it; of several such things, a place draws the furthest from the eye first. Most places have
     * nothing of the kind, and draw nothing here.
     */
    default void seenThrough(final Pass pass, final Camera camera) {
    }

    @Override
    void close();
}
