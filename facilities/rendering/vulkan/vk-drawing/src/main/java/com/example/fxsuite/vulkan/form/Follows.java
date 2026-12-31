package com.example.fxsuite.vulkan.form;

import java.util.List;

/**
 * What one point of a mesh that bends follows: up to four bones, each by its number, and how much of each, which
 * together are all of it.
 */
public record Follows(List<Integer> bones, List<Double> shares) {

    /** The most bones a point may follow. */
    public static final int MOST = 4;

    private static final double CLOSE = 1e-6;

    public Follows {
        bones = List.copyOf(bones);
        shares = List.copyOf(shares);
        if (bones.isEmpty() || bones.size() > MOST || bones.size() != shares.size()) {
            throw new IllegalArgumentException("a point follows one to " + MOST + " bones, each with its share: "
                    + bones + " " + shares);
        }
        double all = 0;
        for (int which = 0; which < bones.size(); which++) {
            if (bones.get(which) < 0 || shares.get(which) < 0) {
                throw new IllegalArgumentException("no bone or share is less than nothing: " + bones + " " + shares);
            }
            all += shares.get(which);
        }
        if (Math.abs(all - 1) > CLOSE) {
            throw new IllegalArgumentException("a point's shares are all of it, not " + all + ": " + shares);
        }
    }

    /** A point that follows one bone alone. */
    public Follows(final int bone) {
        this(List.of(bone), List.of(1.0));
    }

    /** A point that follows two bones, {@code share} of the second and the rest of the first. */
    public Follows(final int first, final int second, final double share) {
        this(List.of(first, second), List.of(1 - share, share));
    }
}
