package com.example.fxsuite.vulkan.develop;

/**
 * An exposure that comes round to what it is asked as an eye does: toward darker quickly, most of the way in
 * {@link #DARKER} seconds, toward lighter slowly, most of the way in {@link #LIGHTER}, each step by the time it
 * takes and never jumping, so the same steps come to the same exposure. The first exposure it is asked is taken at
 * once, not come round to from nothing.
 */
public final class Adapting {

    /** How long it takes to come nineteen twentieths of the way, in seconds: as e to the third goes. */
    private static final double DARKER = 0.5;
    private static final double LIGHTER = 2;
    private static final double WAYS = 3;

    private double ev;
    private boolean begun;

    /** The exposure value it comes to, asked {@code wanted} for {@code seconds}. */
    public double toward(final double wanted, final double seconds) {
        if (!begun) {
            begun = true;
            ev = wanted;
            return ev;
        }
        final double taking = (wanted > ev ? DARKER : LIGHTER) / WAYS;
        ev += (wanted - ev) * (1 - Math.exp(-Math.max(seconds, 0) / taking));
        return ev;
    }

    /** Whether it has been asked anything yet. */
    public boolean begun() {
        return begun;
    }

    /** Asked nothing yet again: the next exposure is taken at once. */
    public void forgotten() {
        begun = false;
    }
}
