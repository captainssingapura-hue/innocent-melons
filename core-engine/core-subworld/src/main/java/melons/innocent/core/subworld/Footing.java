package melons.innocent.core.subworld;

/**
 * What a walk is told of a surface at a spot.
 *
 * @param high how high the surface is there, in centimetres
 * @param grip how well it grips, of one: how quickly a walker comes to the speed it is asked, and stops
 */
public record Footing(double high, double grip) {

    public Footing {
        if (!(grip > 0)) {
            throw new IllegalArgumentException("a surface that grips somewhat: " + grip);
        }
    }
}
