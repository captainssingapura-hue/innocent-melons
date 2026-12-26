package melons.innocent.lifts.spec;

/**
 * Room for one bank of lifts as a building offers it: where it is, and what is wanted there. A building offers so many,
 * and says nothing of what is put in them; whoever installs the lifts finds those that are as is wanted.
 *
 * <p>The middle of the shafts is at {@code across} and {@code along} in the building, heights as the building has them.
 *
 * @param name   what it is called in its building
 * @param across where its middle is, across
 * @param along  and along
 * @param turned how it is turned about the upright, in degrees: its doors are toward along where it is not
 * @param wall   how thick the shafts' front wall is, through which its doorways go, in centimetres
 * @param bank   what is wanted in it
 */
public record Well(String name, double across, double along, double turned, double wall, Bank bank) {

    public Well {
        if (name.isBlank() || !(wall > 0)) {
            throw new IllegalArgumentException("a well has a name, and a wall before it: " + name + ", " + wall);
        }
    }
}
