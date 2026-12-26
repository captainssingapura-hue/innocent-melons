package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * The lines of a bonnet's shell, along its length: each says how something of it is so far ahead of the front axle, in
 * centimetres, on the truck's middle and over the ground.
 *
 * <p>How high its top is, how its nose leans and how low that goes are off the reference's side drawing; the rest is
 * chosen: wide enough ahead for the air's cooler, and behind as wide as the cab.
 *
 * @param half  how far out its sides' lower edges are
 * @param top   how high its middle is
 * @param crown how much lower its shoulders' corners are than that
 * @param lean  how much further in those are than its lower edges
 * @param round how far from a corner it begins to go round
 * @param base  how high its lower edges are
 * @param rake  how much further back its lower edges are than its top
 * @param foot  how high the lower edge of its nose is, under those
 */
public record BonnetLines(Flowing half, Flowing top, Flowing crown, Flowing lean, Flowing round, Flowing base,
                          Flowing rake, double foot) {

    /** Where its back edge is, in the middle, and where its nose begins. */
    static final double BACK = -27;
    static final double NOSE = 112;

    /** The day cab's. */
    BonnetLines() {
        this(new Flowing(List.of(BACK, 10.0, 60.0, 98.0, NOSE), List.of(100.0, 97.0, 86.0, 76.0, 69.0)),
                new Flowing(List.of(BACK, -12.0, 2.1, 88.5, 98.0, 108.0, NOSE),
                        List.of(202.4, 204.0, 199.8, 174.4, 171.1, 166.3, 161.5)),
                new Flowing(List.of(BACK, 60.0, 98.0, NOSE), List.of(6.0, 4.5, 2.5, 3.0)),
                new Flowing(List.of(BACK, 60.0, NOSE), List.of(8.0, 6.0, 3.0)),
                new Flowing(List.of(BACK, 60.0, 98.0, NOSE), List.of(16.0, 14.0, 9.0, 11.0)),
                new Flowing(List.of(BACK, 0.0, 60.0, 85.0, 98.0, NOSE),
                        List.of(127.0, 139.0, 141.0, 136.0, 128.0, 114.0)),
                new Flowing(List.of(BACK, 30.0, 80.0, NOSE), List.of(13.0, 5.0, 0.0, -7.2)), 89.1);
    }
}
