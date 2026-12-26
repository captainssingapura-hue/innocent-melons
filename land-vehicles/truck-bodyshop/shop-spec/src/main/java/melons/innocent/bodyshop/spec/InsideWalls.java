package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.frame.spec.Thicknesses;

import java.util.List;

/**
 * How thick the walls are of what is inside a cab, in centimetres: of each kind that is of sheet or of pipe. What is
 * solid, as a cushion or a shaft is, has none and is not here. All chosen.
 */
public record InsideWalls() {

    /**
     * A kind's.
     *
     * @param part  the kind
     * @param thick how thick its walls are
     */
    private record Wall(Leaf<?> part, double thick) {
    }

    /** {@code others}, and these. */
    Thicknesses added(final Thicknesses others) {
        Thicknesses all = others;
        for (final Wall wall : all()) {
            all = all.with(wall.part(), wall.thick());
        }
        return all;
    }

    /** Whether {@code part} is one that has walls. */
    public boolean has(final Leaf<?> part) {
        return all().stream().anyMatch(w -> w.part().equals(part));
    }

    private List<Wall> all() {
        return List.of(new Wall(new InsideParts.SeatPan(), 0.15), new Wall(new InsideParts.SeatBackFrame(), 0.15),
                new Wall(new InsideParts.SeatBearer(), 0.4), new Wall(new InsideParts.SeatBase(), 0.3),
                new Wall(new InsideParts.SeatArm(), 0.5), new Wall(new InsideParts.SeatFrame(), 0.3),
                new Wall(new InsideParts.SeatTrack(), 0.25), new Wall(new InsideParts.SeatSpring(), 0.4),
                new Wall(new InsideParts.SeatSkirt(), 0.15), new Wall(new InsideParts.SteeringWheelSpokes(), 0.4),
                new Wall(new InsideParts.SteeringColumn(), 0.3), new Wall(new InsideParts.ColumnBracket(), 0.4),
                new Wall(new InsideParts.ColumnShroud(), 0.3), new Wall(new InsideParts.PedalBracket(), 0.4),
                new Wall(new InsideParts.Accelerator(), 0.5), new Wall(new InsideParts.BrakePedal(), 0.8),
                new Wall(new InsideParts.FootRest(), 0.3), new Wall(new InsideParts.BunkBeam(), 0.3),
                new Wall(new InsideParts.BunkPan(), 0.2), new Wall(new InsideParts.BunkFront(), 0.2),
                new Wall(new InsideParts.StrapAnchor(), 0.5));
    }
}
