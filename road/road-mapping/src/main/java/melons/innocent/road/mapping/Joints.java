package melons.innocent.road.mapping;

import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Round;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Reads junctions from the text roads are kept as: a {@code junction}, where its middle is and how high, and what
 * traffic goes round there, if it does, from the middle and how far; after it each
 * {@code arm}, with how far round the corner to the next is, nothing where that is not said; and after that each {@code
 * mouth} of it, where it is from the middle and which way it faces.
 */
final class Joints {

    private static final Set<String> LINES = Set.of("junction", "arm", "mouth");

    private final List<Junction> junctions = new ArrayList<>();
    private final List<Arm> arms = new ArrayList<>();
    private final List<Mouth> mouths = new ArrayList<>();
    private String[] junction = {};
    private String[] arm = {};

    /** Whether {@code line} is of a junction. */
    boolean of(final String[] line) {
        return LINES.contains(line[0]);
    }

    void said(final String[] line) {
        switch (line[0]) {
            case "junction" -> {
                joined();
                junction = line;
            }
            case "arm" -> {
                armed();
                arm = line;
            }
            default -> mouths.add(new Mouth(line[1], number(line[2]), number(line[3]), number(line[4])));
        }
    }

    /** All there were. */
    List<Junction> all() {
        joined();
        return List.copyOf(junctions);
    }

    private void joined() {
        armed();
        if (junction.length > 0) {
            final Junction plain = new Junction(junction[1], number(junction[2]), number(junction[3]), number(
                    junction[4]), arms);
            junctions.add(junction.length < 8 ? plain : plain.round(new Round(number(junction[5]), number(junction[6]),
                    number(junction[7]))));
        }
        junction = new String[] {};
        arms.clear();
    }

    private void armed() {
        if (arm.length > 0) {
            arms.add(new Arm(arm[1], mouths, number(arm[2]) > 0 ? new Given.Stated<>(number(arm[2]))
                    : new Given.Derived<>()));
        }
        arm = new String[] {};
        mouths.clear();
    }

    private double number(final String number) {
        return Double.parseDouble(number);
    }
}
