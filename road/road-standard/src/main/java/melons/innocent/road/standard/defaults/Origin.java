package melons.innocent.road.standard.defaults;

import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.standard.RoadType;

/** Who said it: where an answer was found. */
public sealed interface Origin {

    /** How far from the place itself it was said: the less, the nearer. */
    default int far() {
        return switch (this) {
            case OfSection _ -> 0;
            case OfRoad _ -> 1;
            case OfType _ -> 2;
            case OfCommon _ -> 3;
        };
    }

    /** It was said of the section. */
    record OfSection(RoadSection section) implements Origin {
    }

    /** It was said of the whole road. */
    record OfRoad(String road) implements Origin {
    }

    /** It is so of every road of the type. */
    record OfType(RoadType<?> type) implements Origin {
    }

    /** Nobody said anything nearer, and the common standard did. */
    record OfCommon() implements Origin {
    }
}
