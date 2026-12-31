package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Which section it is: the stretch of road it is of, and the how manieth of that, the first being one. What is under a
 * section is told by the same, for there is one groundwork to each.
 *
 * @param stretch the stretch, by name: one way along a road from one place to another
 * @param number  the how manieth of it, the way that goes
 */
public record SectionId(String stretch, int number) implements Scalar {

    private static final String SECTION = ", section ";

    public SectionId {
        if (stretch == null || stretch.isBlank() || number < 1) {
            throw new IllegalArgumentException("a section is of a stretch, and the first of it is one: " + stretch
                    + ", " + number);
        }
    }

    /** What a section is called that is called by this. */
    public String name() {
        return stretch + SECTION + number;
    }

    /** What the groundwork under it is called: both stand in the world, where no two things are called alike. */
    public String under() {
        return name() + ", its groundwork";
    }

    /** The one a section called {@code name} is, if it is called by one of these. */
    public SectionId(final String name) {
        this(name.substring(0, Math.max(0, name.lastIndexOf(SECTION))), Integer.parseInt(name.substring(name
                .lastIndexOf(' ') + 1)));
    }
}
