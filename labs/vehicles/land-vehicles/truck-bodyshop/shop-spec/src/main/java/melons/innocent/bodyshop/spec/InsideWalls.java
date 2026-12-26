package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.extended.existences.SeatParts;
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
        return List.of(new Wall(new SeatParts.SeatPan(), 0.15), new Wall(new SeatParts.SeatBackFrame(), 0.15),
                new Wall(new SeatParts.SeatBearer(), 0.4), new Wall(new SeatParts.SeatBase(), 0.3),
                new Wall(new SeatParts.SeatArm(), 0.5), new Wall(new SeatParts.SeatFrame(), 0.3),
                new Wall(new SeatParts.SeatTrack(), 0.25), new Wall(new SeatParts.SeatSpring(), 0.4),
                new Wall(new SeatParts.SeatSkirt(), 0.15), new Wall(new ControlParts.SteeringWheelSpokes(), 0.4),
                new Wall(new ControlParts.SteeringColumn(), 0.3), new Wall(new ControlParts.ColumnBracket(), 0.4),
                new Wall(new ControlParts.ColumnShroud(), 0.3), new Wall(new InsideParts.PedalBracket(), 0.4),
                new Wall(new InsideParts.Accelerator(), 0.5), new Wall(new InsideParts.BrakePedal(), 0.8),
                new Wall(new InsideParts.FootRest(), 0.3), new Wall(new InsideParts.BunkBeam(), 0.3),
                new Wall(new InsideParts.BunkPan(), 0.2), new Wall(new InsideParts.BunkFront(), 0.2),
                new Wall(new InsideParts.StrapAnchor(), 0.5));
    }
}
