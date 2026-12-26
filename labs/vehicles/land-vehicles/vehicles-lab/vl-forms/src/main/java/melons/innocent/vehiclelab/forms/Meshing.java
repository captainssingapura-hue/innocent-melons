package melons.innocent.vehiclelab.forms;

/**
 * How far round a gear's teeth are, so that those of another go between them.
 *
 * @param teeth  how many it has
 * @param turned how far round from across toward up the middle of one of them is
 */
public record Meshing(int teeth, double turned) {

    /** One of {@code count} teeth, {@code way} from this one round from across toward up, its teeth between its. */
    public Meshing with(final double way, final int count) {
        return new Meshing(count, way + Math.PI - (double) teeth / count * (turned - way) + Math.PI / count);
    }
}
