package melons.innocent.demos.roads.ride;

/** A machine that may be in a run over a road. */
public enum Machine {

    /** The GLM motorcycle. */
    MOTORCYCLE("The motorcycle"),
    /** The large SUV. */
    SUV("The large SUV"),
    /** The retro saloon. */
    SALOON("The retro saloon");

    private final String called;

    Machine(final String called) {
        this.called = called;
    }

    /** What it is called. */
    public String called() {
        return called;
    }
}
