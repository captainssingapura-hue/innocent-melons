package melons.innocent.grounds.stated;

/** A part of a land's picture that may be there or not, and comes when it is worked out while the land is walked. */
public enum Part {

    LAKES("Lakes"),
    RIVERS("Rivers and streams"),
    HOUSES("Houses, as stand-ins"),
    GROWTH("Trees and crops, one by one");

    private final String called;

    Part(final String called) {
        this.called = called;
    }

    /** What it is called. */
    public String called() {
        return called;
    }
}
