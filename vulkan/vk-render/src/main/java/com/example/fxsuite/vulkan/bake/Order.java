package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.view.Plane;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * What is asked of a baker: pictures of a thing, seen straight on.
 *
 * @param described what makes the thing, in words of whoever asks, all of it: two things that differ in anything are
 *                  described otherwise, and so is a thing whose making has changed
 * @param view      the plane it is seen through
 * @param width     how many points each picture is across: a power of two, four or more
 * @param height    how many down: another, or the same; so a thing much wider than it is tall need not have more of
 *                  them up it than it has across
 * @param facts     what the pictures say, a picture to each, in this order
 * @param reach     how far, in centimetres, what stands about a point may hide sky from it
 * @param toldLater whether whoever wears it says its colour: its pieces are then told a colour only to have what of
 *                  theirs goes by it told apart from what does not
 */
public record Order(String described, Plane view, int width, int height, List<Fact> facts, double reach,
                    boolean toldLater) {

    public Order {
        facts = List.copyOf(facts);
        if (Math.min(width, height) < 4 || Integer.bitCount(width) != 1 || Integer.bitCount(height) != 1) {
            throw new IllegalArgumentException("a bake's pictures are 4, 8, 16 or so on points each way, not " + width
                    + " by " + height);
        }
        if (facts.isEmpty() || facts.stream().distinct().count() != facts.size()) {
            throw new IllegalArgumentException("a bake says something, and each thing once: " + facts);
        }
        if (described.isBlank() || !(reach > 0)) {
            throw new IllegalArgumentException("a bake is of something described, and looks some way about: " + reach);
        }
        if (toldLater && !facts.containsAll(List.of(Fact.COLOUR, Fact.RELIEF))) {
            throw new IllegalArgumentException("what is told its colour later keeps its colour, and beside its shape"
                    + " how much of that is its own: " + facts);
        }
    }

    /** Pictures {@code size} points across and as many down. */
    public Order(final String described, final Plane view, final int size, final List<Fact> facts, final double reach,
                 final boolean toldLater) {
        this(described, view, size, size, facts, reach, toldLater);
    }

    /**
     * The one word a bake is kept and found by: a digest of everything that made it, this and {@code by}, whatever else
     * the baker goes by. Anything changed, another word.
     */
    String word(final String by) {
        final String all = String.join("\n", by, described, view.toString(), width == height ? Integer.toString(width)
                : width + " by " + height, facts.toString(),
                Double.toString(reach), Boolean.toString(toldLater));
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(all.getBytes(
                    StandardCharsets.UTF_8)));
        } catch (final NoSuchAlgorithmException none) {
            throw new IllegalStateException("no SHA-256 here", none);
        }
    }
}
