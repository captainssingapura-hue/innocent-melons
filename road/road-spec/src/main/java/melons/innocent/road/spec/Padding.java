package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * What is built on the ground beside a road, from its edge to whatever faces it there: layers, from the road outwards.
 * One of them takes whatever is left, so that it fits ground of any width from the least there has to be; or there is
 * none at all, and no padding. In centimetres.
 *
 * @param name   what it is called
 * @param layers them
 */
public record Padding(String name, List<Layer> layers) implements Scalar {

    /** What a layer is. */
    public enum Cover {
        /** Grass. */
        GRASS,
        /** Shrubs in flower, cut as a hedge. */
        FLOWERS,
        /** Concrete, or slabs of it. */
        PAVED
    }

    /**
     * Trees on a layer, in a row along the middle of it.
     *
     * @param name  what they are
     * @param every how far it is from one to the next, along the road
     * @param room  how wide the layer has to be for them; narrower, it has none
     * @param crown how far out each reaches: none stands so near a road that passes over
     */
    public record Trees(String name, double every, double room, double crown) implements Scalar {

        public Trees {
            Measure.INSTANCE.named(name, "a tree");
            Measure.INSTANCE.above(every, "how far apart trees are");
            Measure.INSTANCE.least(room, "how much room a tree needs");
            Measure.INSTANCE.least(crown, "how far a crown reaches");
        }
    }

    /**
     * A layer.
     *
     * @param cover what it is
     * @param wide  how wide it is; at the least, if it takes the rest
     * @param high  how high it stands over the ground it is on
     * @param rest  whether it takes whatever is left
     * @param trees what trees stand on it, if any
     */
    public record Layer(Cover cover, double wide, double high, boolean rest, Optional<Trees> trees)
            implements Scalar {

        public Layer {
            Objects.requireNonNull(cover, "cover");
            Objects.requireNonNull(trees, "trees");
            Measure.INSTANCE.least(wide, "how wide a layer is");
            Measure.INSTANCE.least(high, "how high a layer stands");
        }

        /** A layer with no trees. */
        public Layer(final Cover cover, final double wide, final double high, final boolean rest) {
            this(cover, wide, high, rest, Optional.empty());
        }
    }

    public Padding {
        Measure.INSTANCE.named(name, "a padding");
        layers = List.copyOf(layers);
        if (!layers.isEmpty() && layers.stream().filter(Layer::rest).count() != 1) {
            throw new IllegalArgumentException("one layer of " + name + " takes what is left, and no more than one");
        }
    }

    /** How wide the ground has to be for it, at the least. */
    public double least() {
        double least = 0;
        for (final Layer layer : layers) {
            least += layer.wide();
        }
        return least;
    }

    /** How wide each of its layers is on ground {@code wide} across: all of that between them. */
    public List<Double> widths(final double wide) {
        final double left = wide - least();
        if (left < 0) {
            throw new IllegalArgumentException(name + " needs " + least() + " cm, and has " + wide);
        }
        final List<Double> widths = new ArrayList<>();
        layers.forEach(layer -> widths.add(layer.rest() ? layer.wide() + left : layer.wide()));
        return List.copyOf(widths);
    }
}
