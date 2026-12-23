package melons.innocent.houses.core;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.faces.Cover;

/**
 * What a house's frame is made of, and how big its members then are. Whichever it is, its roof is carried on purlins
 * of timber on struts that stand on its tie beams, so one rule lays every roof. The sizes are such as are common,
 * from general knowledge, and measured from no house.
 */
public sealed interface Framed extends Scalar {

    /** How wide a post is, each way. */
    double post();

    /** How wide a beam is, and how high. */
    double beam();

    double high();

    /** Whether a post stands under the ridge on each line between two bays and at each end. */
    boolean ridged();

    /** What its posts, its beams, its floors and its stair are of. */
    Cover cover();

    /** Slender posts of timber, one under the ridge on every line, as the common frame of a mountain village has. */
    record Timber(double post, double beam, double high) implements Framed {

        public Timber {
            if (!(post > beam) || !(beam >= 8) || !(high >= beam)) {
                throw new IllegalArgumentException("a beam no wider than its post nor than it is high");
            }
        }

        /** Posts 20 cm square, beams 14 cm wide and 20 cm high. */
        public Timber() {
            this(20, 14, 20);
        }

        @Override
        public boolean ridged() {
            return true;
        }

        @Override
        public Cover cover() {
            return new Cover(new Materials.Timber());
        }
    }

    /** Square posts and ring beams of reinforced concrete, nothing standing within the house. */
    record Concrete(double post, double beam, double high) implements Framed {

        public Concrete {
            if (!(post > beam) || !(beam >= 14) || !(high >= beam)) {
                throw new IllegalArgumentException("a beam no wider than its post nor than it is high");
            }
        }

        /** Posts 30 cm square, beams 24 cm wide and 30 cm high. */
        public Concrete() {
            this(30, 24, 30);
        }

        @Override
        public boolean ridged() {
            return false;
        }

        @Override
        public Cover cover() {
            return new Cover(new Materials.Concrete());
        }
    }
}
