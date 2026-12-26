package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Levelled;
import melons.innocent.core.index.Mesh;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.ByBlocks;
import melons.innocent.core.subworld.Feeding;
import melons.innocent.core.subworld.Inner;
import melons.innocent.core.subworld.Paired;
import melons.innocent.core.subworld.Room;
import melons.innocent.core.subworld.Rooms;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeMap;

/**
 * Sub-worlds entered in the core's spatial index, stepping by ten from a kilometre to a metre, with the room there
 * is among them and how big a figure is taken to be: what any {@link Setting} made of sub-worlds is built on.
 */
public final class Entered {

    /** The levels: a kilometre at the top and three steps of ten under it, the finest a metre. */
    private static final double TOP = 100_000;
    private static final int LEVELS = 3;
    private static final int STEP = 10;
    /** How wide and how tall a figure of full size is taken to be, in centimetres. */
    private static final double WIDE = 64;
    private static final double TALL = 188;

    private final Levelled index = new Levelled(new Mesh(TOP, LEVELS, STEP));
    private final Map<String, Inner> worlds = new TreeMap<>();
    private final Rooms rooms;
    private double scale = 1;

    /** {@code things} entered, each feeding an engine as {@code bound} says of its kind, or by its plain blocks. */
    public Entered(final List<Inner> things, final Map<Pairing.Pair, Feeding<Room>> bound) {
        for (final Inner thing : things) {
            worlds.put(thing.name(), thing);
            index.entered(thing);
        }
        this.rooms = new Rooms(index, worlds, new Paired<>(new Pairing(new SubWorlds().tree(),
                new SubEngines().tree()), bound, new ByBlocks(index.mesh().size(LEVELS))), new SubEngines.Jetpack());
    }

    /** The index they are entered in. */
    public Levelled index() {
        return index;
    }

    /** The sub-world called {@code name}, if there is one. */
    public Optional<Inner> world(final String name) {
        return Optional.ofNullable(worlds.get(name));
    }

    /** How many sub-worlds there are, and how many have had their room made. */
    public int worlds() {
        return worlds.size();
    }

    public int made() {
        return rooms.made();
    }

    /** From now on a figure is taken to be {@code share} of its full size. */
    public void sized(final double share) {
        scale = share;
    }

    /** How big a figure is, of its full size; and how wide and how tall that makes it, in centimetres. */
    public double scale() {
        return scale;
    }

    public double wide() {
        return WIDE * scale;
    }

    public double tall() {
        return TALL * scale;
    }

    /** The box round a figure whose feet are at {@code feet}: as wide and deep as its shoulders, as tall as it is. */
    public Bounds figure(final Spot feet) {
        final double half = wide() / 2;
        return new Bounds(feet.minus(new Spot(half, 0, half)), feet.plus(new Spot(half, tall(), half)));
    }

    /** What has a block anywhere in {@code where}, to a metre. */
    public SortedSet<String> named(final Bounds where) {
        return index.within(where, LEVELS, new While(true));
    }

    /** What is within {@code perimeter}, found once for a tick. */
    public Rooms.Near around(final Bounds perimeter) {
        return rooms.around(perimeter);
    }

    /** The sub-worlds that leave no room for the box {@code figure}. */
    public SortedSet<String> barring(final Bounds figure) {
        return rooms.barring(figure);
    }
}
