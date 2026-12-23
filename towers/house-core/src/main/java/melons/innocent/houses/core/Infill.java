package melons.innocent.houses.core;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.faces.Cover;

/** What a house's walls are filled in with between its posts, which bears nothing: how thick it is, and of what. */
public sealed interface Infill extends Scalar {

    double thick();

    Cover cover();

    /** Blocks of dried earth and straw. */
    record Adobe() implements Infill {

        @Override
        public double thick() {
            return 14;
        }

        @Override
        public Cover cover() {
            return new Cover(new Materials.Adobe());
        }
    }

    /** Grey brick, half a brick thick. */
    record GreyBrick() implements Infill {

        @Override
        public double thick() {
            return 12;
        }

        @Override
        public Cover cover() {
            return new Cover(new Materials.ChineseGreyBrick());
        }
    }

    /** Whatever is under it, rendered over and painted a colour, so much red, green and blue. */
    record Rendered(double red, double green, double blue) implements Infill {

        @Override
        public double thick() {
            return 12;
        }

        @Override
        public Cover cover() {
            return new Cover(new Materials.Render(), red, green, blue, false);
        }
    }

    /** Boards of timber. */
    record Boards() implements Infill {

        @Override
        public double thick() {
            return 4;
        }

        @Override
        public Cover cover() {
            return new Cover(new Materials.Timber());
        }
    }
}
