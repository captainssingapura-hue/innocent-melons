package melons.innocent.frame.pickup.axles;

/**
 * How big an anti-roll bar and its links are, in centimetres.
 *
 * @param round how far round the bar is
 * @param wall  how thick its wall is; as much as it is round where it is solid
 * @param bent  how far round it is bent into its arms
 * @param in    how far inboard of its links its arms are
 * @param pin   how far round the pins its links are on are
 * @param eye   how far round the links' eyes are
 * @param wide  how long those are across
 * @param rod   how far round the links are between them
 */
record BarSize(double round, double wall, double bent, double in, double pin, double eye, double wide, double rod) {

    /** The light pickup's: as thick as some are, 36 mm, and hollow. */
    BarSize() {
        this(1.8, 0.45, 5, 3.3, 0.75, 1.5, 1.8, 0.7);
    }

    boolean solid() {
        return wall >= round;
    }
}
