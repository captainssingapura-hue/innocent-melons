package melons.innocent.rack.spec;

/**
 * Where a vehicle may be held still, said as the right one of a pair, in centimetres.
 *
 * @param name  what it is called: "front"
 * @param out   how far it is from the vehicle's middle
 * @param along how far ahead of the front axle; behind it, less than nought
 * @param up    how high what is held is over the ground, its underside
 * @param wide  how wide a rail is there, for a jaw to go round; nought where there is only something flat to go under
 */
public record Hold(String name, double out, double along, double up, double wide) {

    public Hold {
        if (name == null || name.isBlank() || !(out > 0 && up > 0 && wide >= 0)) {
            throw new IllegalArgumentException("somewhere on the right to be held: " + name);
        }
    }
}
