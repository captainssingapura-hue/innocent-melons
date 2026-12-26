package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.VehicleParts.VehiclePart;

/**
 * What a driver steers by, among a vehicle's parts ({@link VehicleParts}): the same kinds in a car, a pickup or a
 * truck, each made to its own figures. What that turns, under the floor, is in {@link AxleParts}.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code ControlParts.md}.
 * Their tree is the vehicle parts', {@link VehicleParts#tree()}.
 */
public final class ControlParts {

    private ControlParts() {
    }

    // SteeringControl: what is turned by hand, and what holds it
    public record SteeringControl() implements L1<VehiclePart> {
        public VehiclePart parent() { return new VehiclePart(); }
    }
    public record SteeringWheelRim() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record SteeringWheelSpokes() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record HornPad() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record SteeringShaft() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record SteeringColumn() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record ColumnBracket() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record ColumnShroud() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
    public record ColumnStalk() implements Leaf<SteeringControl> {
        public SteeringControl parent() { return new SteeringControl(); }
    }
}
