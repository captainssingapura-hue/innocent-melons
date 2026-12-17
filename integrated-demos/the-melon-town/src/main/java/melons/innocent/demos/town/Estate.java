package melons.innocent.demos.town;

import java.util.List;

/** What stands in a town: its buildings, each built once, and where each stands. */
interface Estate {

    /** Each design there is of them. */
    List<Design> designs();

    /** Every building of a town {@code cell} across, on the land that its {@code roads} leave. */
    List<Housing.Block> blocks(double cell, Roads roads);
}
