package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * What a cab's door turns on and is opened by, and what is held on to beside it, on the right, in the cab's own frame,
 * in centimetres. The handle's hollow is where the reference's side drawing has it and as high and as wide, its hinder
 * lower corner cut off to clear the door's frame; the rest is chosen: the hinges outside, both about one line over the
 * gap ahead of the door, as nothing of the door goes into its post then however wide it is opened.
 *
 * @param hinge  a hinge
 * @param handle the handle
 * @param grab   what is held on to
 */
public record DoorHardware(Hinge hinge, Handle handle, Grab grab) {

    /**
     * A hinge: a leaf on the strip of skin over the post, a longer one on the door, their knuckles round a pin.
     *
     * @param along how far along the pin is
     * @param ups   how high the middles of the two are, the lower first
     * @param high  how high one is
     * @param mid   how much of that is the door's knuckle
     * @param round how far round a knuckle is
     * @param pin   and the pin
     * @param ahead how far ahead of the pin the post's leaf goes
     * @param back  how far behind it the door's does
     */
    public record Hinge(double along, List<Double> ups, double high, double mid, double round, double pin,
                        double ahead, double back) {

        public Hinge {
            ups = List.copyOf(ups);
        }
    }

    /**
     * A handle: a hollow in the skin, and an upright bar in that, a hand's room behind it.
     *
     * @param cup    the hollow's outline, its corners sharp
     * @param corner how round they are made
     * @param rim    how far it goes on round that behind the skin
     * @param deep   how deep it is
     * @param bar    the bar's outline, along and up
     * @param proud  how far out of the skin's inner face the bar's inner is
     * @param lock   where the lock's barrel is, along and up
     */
    public record Handle(Traced cup, double corner, double rim, double deep, Traced bar, double proud, Place lock) {

        /** The hollow's outline, {@code by} wider all round. */
        public Traced cup(final double by) {
            return cup.grown(by).rounded(corner);
        }
    }

    /**
     * A bar to hold on to: a pipe, bent in at both ends to a foot on the skin.
     *
     * @param along how far along it is
     * @param low   how high the middle of its lower foot is
     * @param high  and of its upper
     * @param round how far round it is
     * @param clear how much room there is behind it
     * @param foot  how long its feet are and how wide
     */
    public record Grab(double along, double low, double high, double round, double clear, Place foot) {
    }

    /** The day cab's and the sleeper's. */
    public DoorHardware() {
        this(new Hinge(138.75, List.of(22.0, 62.0), 12, 3.8, 1, 0.5, 2.5, 10),
                new Handle(new Traced(List.of(28.0, 38.6, 44.9, 44.9, 28.0), List.of(30.0, 19.4, 19.4, 45.1, 45.1)),
                        2.5, 0.9, 3.2, new Traced(37.4, 40.8, 22, 39.5).rounded(1), 0.1, new Place(0, 42.3, 36.5)),
                new Grab(17.4, 32, 84, 1.5, 4.4, new Place(0, 6, 3.6)));
    }
}
