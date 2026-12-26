package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Obstacles;
import melons.innocent.driving.roads.Underfoot;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What there is to stand on over a road in a tunnel, on it, and where a road is in a trench. */
@Tag("slow")
class GroundTest {

    private final Roads roads = new Kept().roads();
    private final Underfoot underfoot = new Underfoot(roads);

    /** The ground over a tunnel is there as any ground is; and where a road is in a trench, it is open. */
    @Test
    void theGroundOverThemStillThere() {
        final Row under = roads.row("CTE 1", 1_250_000);
        final double x = under.x(-700);
        final double z = under.z(-700);
        final Obstacles world = underfoot.at(x, z);
        assertEquals(0, world.footing(x, z, 20, 60).height(), 1);
        assertEquals(under.up(), world.footing(x, z, 20, under.up() + 60).height(), 5);
        final Row open = roads.row("CTE 1", 1_025_000);
        assertEquals(open.up(), underfoot.at(open.x(-700), open.z(-700)).footing(open.x(-700), open.z(-700), 20, 60)
                .height(), 5);
    }
}
