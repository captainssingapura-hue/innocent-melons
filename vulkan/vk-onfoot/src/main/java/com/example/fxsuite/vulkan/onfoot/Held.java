package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.physics.existences.Movements;

import java.util.ArrayList;
import java.util.List;

/**
 * What a walk's figure is said to have in its hands as it begins: a few plain words, each a kind of hold, in the
 * order they are said. A sword is held in one hand; a melon is carried in both; a gun is held in both along its
 * length. Said together, as a sword and a melon, they are taken up in that order, and where two want a hand the
 * later has it.
 *
 * @param said the words, parted by commas or plus signs; nothing, for empty hands
 */
public record Held(String said) {

    /** What {@code -Dbench.holds=} says. */
    public Held() {
        this(System.getProperty("bench.holds", ""));
    }

    /** The kinds of hold said, in order. */
    public List<Leaf<?>> kinds() {
        final List<Leaf<?>> kinds = new ArrayList<>();
        for (final String word : said.split("[,+]")) {
            switch (word.trim().toLowerCase(java.util.Locale.ROOT)) {
                case "" -> { }
                case "sword" -> kinds.add(new Movements.GenericOneHanded());
                case "melon" -> kinds.add(new Movements.GenericCarry());
                case "gun" -> kinds.add(new Movements.GenericTwoHanded());
                default -> throw new IllegalArgumentException("a figure holds a sword, a melon or a gun, not "
                        + word.trim() + ": " + said);
            }
        }
        return kinds;
    }
}
