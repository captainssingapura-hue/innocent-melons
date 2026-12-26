package melons.innocent.grounds.works.under;

import java.util.List;

/**
 * The earthwork under something that is no strip but an area, such as a junction, as specified: what it is under, all
 * of it, how its side goes all round where it is dug in and where it is banked up, and how deep its own earth is. Its
 * surface is had from what it supports. It is written beforehand, and says nothing of the land.
 *
 * @param name   what it is called
 * @param of     what it supports, by name
 * @param dug    how its side goes up where it is dug in
 * @param banked and down where it is banked up
 * @param deep   how deep its own earth is under its surface and its side, in metres
 */
public record Formation(String name, String of, Sides.Side dug, Sides.Side banked, double deep)
        implements Supporting {

    /** How long something that goes along nothing is taken to be, all of it: there is no part of it. */
    public static final double WHOLE = 1;

    @Override
    public List<Part> supports() {
        return List.of(new Part(of, 0, WHOLE));
    }
}
