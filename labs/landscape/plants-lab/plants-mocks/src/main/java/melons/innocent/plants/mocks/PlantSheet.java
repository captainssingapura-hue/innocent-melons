package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A plant's sheet: the figures whoever plants it, draws it or walks into it goes by, and all they go by. In
 * centimetres, at its own size, its foot or its patch's middle at nothing. A tint is so much red, green and blue.
 */
public sealed interface PlantSheet {

    /** How high the top of it is; of a patch, the highest of what is in it. */
    double high();

    /** How far a patch of it reaches from its middle each way: nothing, for what stands one by one. */
    double aside();

    /**
     * What stands by itself: a tree.
     *
     * @param trunk  its trunk
     * @param crown  its crown
     * @param snowed whether snow lies on it
     */
    record Standing(Trunk trunk, Crown crown, boolean snowed) implements PlantSheet {

        /** One with nothing lying on it. */
        public Standing(final Trunk trunk, final Crown crown) {
            this(trunk, crown, false);
        }

        /** The same tree with another crown. */
        Standing crowned(final Crown other) {
            return new Standing(trunk, other, snowed);
        }

        @Override
        public double high() {
            return crown.top();
        }

        @Override
        public double aside() {
            return 0;
        }
    }

    /**
     * A trunk.
     *
     * @param high how high it goes on, into its crown
     * @param out  how far it is from its middle to its bark
     * @param met  up to how high the tree is run into: about its crown's middle
     * @param tint its bark
     */
    record Trunk(double high, double out, double met, Vec3 tint) {
    }

    /**
     * A patch of what nobody planted.
     *
     * @param aside  how far it reaches from its middle each way
     * @param strewn what is strewn over it
     */
    record Wild(double aside, List<Strewn> strewn) implements PlantSheet {

        public Wild {
            strewn = List.copyOf(strewn);
        }

        @Override
        public double high() {
            return strewn.stream().mapToDouble(Strewn::high).max().orElse(0);
        }
    }

    /**
     * A patch of a field, of one crop as it stands full grown. It has a whole number of rows and of plants in each, so
     * that patches laid side by side are one field and nobody sees where one ends.
     *
     * @param rows  how it is planted
     * @param habit how a plant of it grows
     * @param high  how high one is, over the soil it stands in
     * @param wide  how wide one is
     * @param leaf  its leaves
     * @param bears what it is grown for, or whatever else of it is seen that is no leaf
     */
    record Crop(Rows rows, Habit habit, double high, double wide, Vec3 leaf, Vec3 bears) implements PlantSheet {

        /** How far a patch of any field reaches: half a square of the land-cover map. */
        public static final double ASIDE = 500;

        @Override
        public double aside() {
            return ASIDE;
        }
    }

    /**
     * How a crop is planted.
     *
     * @param many  how many rows there are to a patch
     * @param each  how many plants to a row of it
     * @param ridge how high the soil is drawn up along a row
     */
    record Rows(int many, int each, double ridge) {

        /** How far one row is from the next. */
        public double apart() {
            return 2 * Crop.ASIDE / many;
        }

        /** How far one plant of a row is from the next. */
        public double along() {
            return 2 * Crop.ASIDE / each;
        }
    }

    /** How a plant of a crop grows, by which it is told from others at a glance. */
    enum Habit {
        /** A round head sitting in a cup of broad outer leaves: a cabbage; a cauliflower, its head another colour. */
        HEADED,
        /** Loose leaves one within another, with no head. */
        ROSETTE,
        /** One upright stalk, long leaves arching from it to either side, and a tassel over them. */
        STALKED,
        /** Tied up to a stake that shows over it, its fruit hanging among its leaves. */
        STAKED,
        /** A low bush, meeting the next along its row. */
        BUSHY,
        /** Drilled close, so that a field is one stand of it: blades, and an ear upright on each stalk. */
        EARED,
        /** Drilled close too, its heads flat and broad over its leaves: in flower. */
        FLOWERED
    }
}
