package melons.innocent.rack.spec;

/**
 * One of the rack's posts, as figures, in centimetres: a barrel, a ram that oil pushes up and down in it, a load cell
 * and a pan. How long it is follows from how far it moves.
 *
 * @param stroke   how far its ram moves, from its lowest to its highest
 * @param bore     how far round the inside of its barrel is, from its middle
 * @param rod      and its rod
 * @param wall     how thick its barrel is
 * @param pressure how hard its oil pushes at most, in megapascals
 * @param saddle   the plate it stands on
 * @param pan      what the tyre stands on
 */
public record Post(double stroke, double bore, double rod, double wall, double pressure, Saddle saddle, Pan pan) {

    /** The barrel's foot; how near its foot and its head the piston comes; the piston; the head the rod slides in. */
    public static final double FOOT = 3;
    public static final double CUSHION = 2;
    public static final double PISTON = 7;
    public static final double HEAD = 8;
    /** How far out the rod still is when the ram is lowest; how high the load cell is. */
    public static final double SHOWN = 2;
    public static final double CELL = 6;
    /** What a wheel put down hard presses with, for each kilogram it carries standing. */
    private static final double SAFE = 3;
    private static final double G = 9.81;

    public Post {
        if (!(stroke > 0 && rod > 0 && bore > rod && wall > 0 && pressure > 0)) {
            throw new IllegalArgumentException("a ram that moves, its rod slimmer than its barrel's bore: " + stroke
                    + ", " + rod + " in " + bore);
        }
    }

    /** How long its barrel is. */
    public double barrel() {
        return FOOT + CUSHION + PISTON + stroke + HEAD;
    }

    /** How high the pan's top is over the bed, the ram half way. */
    public double standing() {
        return saddle.thick() + barrel() + SHOWN + stroke / 2 + CELL + pan.thick();
    }

    /** How far up or down of half way it goes. */
    public double reach() {
        return stroke / 2;
    }

    /** How heavy a wheel it carries, in kilograms: a third of what its oil could hold up, so it can be shaken. */
    public double carries() {
        // megapascals on square centimetres: a hundred newtons each
        return pressure * 100 * Math.PI * bore * bore / G / SAFE;
    }
}
