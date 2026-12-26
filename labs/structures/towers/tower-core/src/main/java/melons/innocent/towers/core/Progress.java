package melons.innocent.towers.core;

/**
 * How far a tower has come, in storeys, from its three gauges: how many of its core stand, how many of its frame, and
 * how many are closed in.
 */
record Progress(Skeleton skeleton, Built built) {

    /** What a share is forgiven for being a hair short of a whole storey. */
    private static final double NEARLY = 1e-9;

    /** How many storeys of its frame stand. */
    int frame() {
        return (int) Math.ceil(built.frame() * skeleton.storeys() - NEARLY);
    }

    /** How many storeys are closed in. */
    int closed() {
        return (int) Math.floor(built.envelope() * skeleton.storeys() + NEARLY);
    }

    /** How high its frame's top floor is. */
    double top() {
        return skeleton.levels().get(frame());
    }

    /** How high it is closed in to. */
    double closedTop() {
        return skeleton.levels().get(closed());
    }

    /** How high its core stands. */
    double coreTop() {
        return skeleton.levels().get((int) Math.ceil(built.core() * skeleton.storeys() - NEARLY));
    }

    /** Whether it is still being built. */
    boolean building() {
        return !built.whole();
    }
}
