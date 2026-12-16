package melons.innocent.lifts.spec;

/**
 * Where a lift stops: its doorway is in the shaft's front wall.
 *
 * @param name what the floor is called, as the building has it: "27", "G"
 * @param high how high its floor is, in centimetres
 */
public record Landing(String name, double high) {

    public Landing {
        if (name.isBlank()) {
            throw new IllegalArgumentException("a landing has a name");
        }
    }
}
