package melons.innocent.testkit;

/** What a thing under test stands in: only how the ground round it is laid, which is level everywhere. */
public enum Site {
    /** The map's own ground, ruled every ten metres: for judging sizes by. */
    RULED("the test ground, ruled every 10 m"),
    /** Paved blocks with streets between them, the thing in one of them, a street before it. */
    CITY("city streets"),
    /** A yard of bare earth by a gravelled lane, with grass and ploughed fields round. */
    VILLAGE("a village lane"),
    /** A court of stone flags in gravel, with a way leading up to it. */
    COURT("a stone court"),
    /** Mown grass, with gravel round the thing and paths to it. */
    PARK("a park"),
    /** Bare earth as far as it goes. */
    EARTH("bare earth"),
    /** Sand as far as it goes. */
    SAND("sand");

    private final String called;

    Site(final String called) {
        this.called = called;
    }

    /** What it is called. */
    public String called() {
        return called;
    }
}
