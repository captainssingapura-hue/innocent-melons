package melons.innocent.towers.core;

/**
 * How far a tower has come, from how much of it is built: its frame is up sooner than the whole, and its
 * core ahead of its frame. What closes it in is its panels' to say.
 */
record Progress(Skeleton skeleton, Built built) {

    /** How much sooner the frame is up than the whole. */
    private static final double AHEAD = 1.3;

    /** How many storeys of its frame stand. */
    int frame() {
        return Math.min(skeleton.storeys(), (int) Math.ceil(built.share() * skeleton.storeys() * AHEAD));
    }

    /** How high its frame's top floor is. */
    double top() {
        return skeleton.levels().get(frame());
    }

    /** How high its core stands: a storey over its frame, till the frame is at the roof. */
    double coreTop() {
        return skeleton.levels().get(Math.min(skeleton.storeys(), frame() + 1));
    }

    /** Whether it is still being built. */
    boolean building() {
        return built.share() < 1;
    }
}
