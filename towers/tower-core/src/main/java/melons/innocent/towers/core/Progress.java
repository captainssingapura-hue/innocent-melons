package melons.innocent.towers.core;

/**
 * How far a tower has come, from how much of it is built: its frame goes up ahead of what closes it in, and its core
 * ahead of its frame.
 */
record Progress(Skeleton skeleton, Built built) {

    /** How much sooner the frame is up than the whole, and how late the envelope begins. */
    private static final double AHEAD = 1.3;
    private static final double LATE = 0.2;

    /** How many storeys of its frame stand. */
    int frame() {
        return Math.min(skeleton.storeys(), (int) Math.ceil(built.share() * skeleton.storeys() * AHEAD));
    }

    /** How many storeys are closed in. */
    int closed() {
        return built.share() >= 1 ? skeleton.storeys() : Math.min(frame(), (int) Math.floor(
                Math.max(0, built.share() - LATE) / (1 - LATE) * skeleton.storeys()));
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
