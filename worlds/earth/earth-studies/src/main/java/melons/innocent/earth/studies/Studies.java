package melons.innocent.earth.studies;

import java.util.List;

/** Every study there is of the Earth: one more is one more here. */
public record Studies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new NortheastChina().study(), new SouthChina().study());
    }
}
