package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Requirement;

import java.util.Objects;

/**
 * A section, and what it is of: a road, or an intersection. What class of road it is built to is its owner's to say,
 * unless it says so itself.
 *
 * @param section it
 * @param of      what it is of
 * @param asked   what class of road it is, if not as its owner has it
 * @param dressed what it has besides its pavement, if not as its owner has it
 */
public record Owned(Section section, Owner of, Given<Requirement> asked, Given<Dressing> dressed)
        implements Scalar {

    /** What a section may be of, by its name. */
    public sealed interface Owner extends Scalar {

        String name();

        /** A road. */
        record OfRoad(String name) implements Owner {
        }

        /** An intersection. */
        record OfIntersection(String name) implements Owner {
        }
    }

    public Owned {
        Objects.requireNonNull(section, "section");
        Objects.requireNonNull(of, "of");
        Objects.requireNonNull(asked, "asked");
        Objects.requireNonNull(dressed, "dressed");
    }

    /** Dressed as its owner is. */
    public Owned(final Section section, final Owner of, final Given<Requirement> asked) {
        this(section, of, asked, new Given.Derived<>());
    }

    /** Its class its owner's. */
    public Owned(final Section section, final Owner of) {
        this(section, of, new Given.Derived<>());
    }
}
