package melons.innocent.extended.controls;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.ControlParts;

/**
 * How thick the walls are of what a vehicle is steered by, in centimetres: of each kind that is of sheet or of pipe.
 * All chosen.
 *
 * @param spokes  its wheel's spokes'
 * @param column  its column's
 * @param bracket what that hangs by's
 * @param shroud  the case's round it
 */
public record SteeringWalls(double spokes, double column, double bracket, double shroud) {

    /** As they come. */
    public SteeringWalls() {
        this(0.4, 0.25, 0.3, 0.3);
    }

    /** Whether {@code kind} is one that has walls. */
    public boolean has(final Leaf<?> kind) {
        return kind instanceof ControlParts.SteeringWheelSpokes || kind instanceof ControlParts.SteeringColumn
                || kind instanceof ControlParts.ColumnBracket || kind instanceof ControlParts.ColumnShroud;
    }

    /** How thick those of {@code kind} are. */
    public double of(final Leaf<?> kind) {
        return switch (kind) {
            case ControlParts.SteeringWheelSpokes is -> spokes;
            case ControlParts.SteeringColumn is -> column;
            case ControlParts.ColumnBracket is -> bracket;
            case ControlParts.ColumnShroud is -> shroud;
            default -> throw new IllegalArgumentException(kind + " has no walls");
        };
    }

    /** The same, {@code kind}'s so thick instead. */
    public SteeringWalls with(final Leaf<?> kind, final double thick) {
        return switch (kind) {
            case ControlParts.SteeringWheelSpokes is -> new SteeringWalls(thick, column, bracket, shroud);
            case ControlParts.SteeringColumn is -> new SteeringWalls(spokes, thick, bracket, shroud);
            case ControlParts.ColumnBracket is -> new SteeringWalls(spokes, column, thick, shroud);
            case ControlParts.ColumnShroud is -> new SteeringWalls(spokes, column, bracket, thick);
            default -> throw new IllegalArgumentException(kind + " has no walls");
        };
    }
}
