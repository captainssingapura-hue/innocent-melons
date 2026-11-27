package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.physics.existences.Movements;

import java.util.List;
import java.util.Locale;

/**
 * The ways of going on foot a walk can be put through, in the order a key steps through them: a walk, then the
 * Chinese drill's quick march and parade step, then the British drill's quick march and slow march. Each is a
 * leaf of the movements' tree, a word a walk's option knows it by, and a name written over the picture.
 *
 * @param at which of them, counted from the walk
 */
public record Gaits(int at) {

    /** One of them: its leaf, the word it is asked for by, and what it is called over the picture. */
    private record Way(Leaf<?> leaf, String word, String name) {
    }

    /** The way {@code -Dbench.gait=} says: walk, qibu, zhengbu, british or slow; a walk unless said. */
    public Gaits() {
        this(System.getProperty("bench.gait", "walk"));
    }

    /** The way called {@code word}. */
    public Gaits(final String word) {
        this(new Gaits(0).found(word));
    }

    private List<Way> ways() {
        return List.of(new Way(new Movements.GenericWalk(), "walk", "WALK"),
                new Way(new Movements.QuickMarch(), "qibu", "QIBU  QUICK MARCH"),
                new Way(new Movements.ParadeStep(), "zhengbu", "ZHENGBU  PARADE STEP"),
                new Way(new Movements.BritishQuickMarch(), "british", "BRITISH QUICK MARCH"),
                new Way(new Movements.BritishSlowMarch(), "slow", "BRITISH SLOW MARCH"));
    }

    private int found(final String word) {
        final List<Way> ways = ways();
        for (int way = 0; way < ways.size(); way++) {
            if (ways.get(way).word().equals(word.trim().toLowerCase(Locale.ROOT))) {
                return way;
            }
        }
        throw new IllegalArgumentException("a walk goes by walk, qibu, zhengbu, british or slow, not " + word);
    }

    /** The leaf of the movements' tree it is. */
    public Leaf<?> leaf() {
        return ways().get(at).leaf();
    }

    /** What it is called over the picture. */
    public String name() {
        return ways().get(at).name();
    }

    /** The one after it, round to the walk again after the last. */
    public Gaits next() {
        return new Gaits((at + 1) % ways().size());
    }
}
