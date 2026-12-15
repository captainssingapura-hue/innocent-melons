package melons.innocent.road.core;

/**
 * The width of a strip across a road, a lane, a verge, a footway, in centiwide. A strip is added where it widens from
 * nothing, and dropped where it narrows to nothing; the number of lanes is no attribute of its own.
 *
 * @param wide how wide, nothing or more
 */
public record Width(double wide) implements RoadProfileAttribute<Width> {

    public Width {
        if (!(wide >= 0) || !Double.isFinite(wide)) {
            throw new IllegalArgumentException("a strip is nothing wide or wider, not " + wide);
        }
    }

    @Override
    public int compareTo(final Width other) {
        return Double.compare(wide, other.wide);
    }
}
