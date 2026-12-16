package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.moves.Barring;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Rooms;
import melons.innocent.core.subworld.Walkable;

import java.util.List;
import java.util.SortedSet;

/**
 * What a figure goes about in, as whatever moves it asks: how big the figure is taken to be, what surfaces there are
 * to walk on, and what leaves no room for it. A town is one, and a playground of things to be walked over another;
 * an engine that walks in one walks in any.
 */
public interface Setting {

    /** How big a figure is, of its full size. */
    double scale();

    /** How wide a figure is, in centimetres. */
    double wide();

    /** How tall a figure is, in centimetres. */
    double tall();

    /** The box round a figure whose feet are at {@code feet}. */
    Bounds figure(Spot feet);

    /** The surfaces said outright, wherever the figure is: the ground, and what lies as its own mathematics says. */
    List<Walkable> surfaces();

    /** What is anywhere in {@code where}, by name, and no more than that: what the next three are asked of. */
    SortedSet<String> named(Bounds where);

    /**
     * Of the surfaces said outright, those that may be near where {@code names} are: all of them, unless a setting has
     * many and tells them apart.
     */
    default List<Walkable> surfaces(final SortedSet<String> names) {
        return surfaces();
    }

    /** What there is to stand on of each thing among {@code names}, besides. */
    List<Walkable> within(SortedSet<String> names);

    /** Each thing among {@code names} as it stands in a walker's way, and the surface it truly is. */
    List<? extends Barring> solids(SortedSet<String> names);

    /**
     * How far one sees from {@code from} straight to {@code to}, with a little room round the line, of the way: all of
     * it, in a setting that does not say what stands between.
     */
    default double clear(final Spot from, final Spot to) {
        return 1;
    }

    /**
     * How often what stands in it has been changed: whoever keeps what it was told gathers it again when this is
     * another. Nothing in most settings ever changes.
     */
    default long changed() {
        return 0;
    }

    /**
     * How fast {@code on} goes where {@code spot} of the world is on it, in centimetres a second: nowhere, in a setting
     * where nothing moves.
     */
    default Spot going(final Walkable on, final Spot spot) {
        return new Spot(0, 0, 0);
    }

    /** What is within {@code perimeter}, found once for a tick: coarsely, then finely, then the room there. */
    Rooms.Near around(Bounds perimeter);

    /** What leaves no room for the box {@code figure}. */
    SortedSet<String> barring(Bounds figure);
}
