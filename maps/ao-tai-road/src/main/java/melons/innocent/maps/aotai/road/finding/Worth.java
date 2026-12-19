package melons.innocent.maps.aotai.road.finding;

/**
 * What a metre of road costs, against a metre of it lying on the ground: the higher its deck over that the more, and
 * far more for each metre it is cut in. Estimates, only to weigh one line against another.
 */
record Worth() {

    private static final double LOW = 4;
    private static final double RAISED = 0.02;
    private static final double CUT = 0.3;
    /** How far from the crest a line may go for nothing, and how far more costs as much again. */
    private static final double BY = 100;
    private static final double AWAY = 1_500;
    /** How far off the height it is planned at it may be for nothing, and what each metre more costs. */
    private static final double LOOSE = 10;
    private static final double PLANNED = 0.025;

    /** With its deck so many metres over the ground; in it, below nothing. */
    double over(final double metres) {
        return metres >= LOW ? 1 + RAISED * metres : metres >= 0 ? 1 : 1 - CUT * metres;
    }

    /** What is added so many metres over the height it is planned at, or under that. */
    double planned(final double metres) {
        return PLANNED * Math.max(0, Math.abs(metres) - LOOSE);
    }

    /** What is added so far from the crest. */
    double off(final double metres) {
        return Math.max(0, metres - BY) / AWAY;
    }
}
