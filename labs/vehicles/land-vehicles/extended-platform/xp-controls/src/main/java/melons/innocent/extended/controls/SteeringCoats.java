package melons.innocent.extended.controls;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.vehiclelab.forms.Coat;

import java.util.Optional;

/** What the parts of what a vehicle is steered by are seen in, by their kind, where that is not as their group is. */
public record SteeringCoats() {

    private static final String LEVER = "#5b6167";

    /** What one of {@code kind} is, if it is any of these. */
    public Optional<Coat> of(final Leaf<?> kind) {
        return switch (kind) {
            case ControlParts.SteeringShaft shaft -> Optional.of(new Coat(Coat.Kind.STEEL));
            case ControlParts.ColumnStalk stalk -> Optional.of(new Coat(Coat.Kind.GLOSS_PAINT, LEVER));
            case ControlParts.SteeringWheelRim rim -> Optional.of(new Coat(Coat.Kind.RUBBER));
            case ControlParts.HornPad pad -> Optional.of(new Coat(Coat.Kind.RUBBER));
            case ControlParts.ColumnShroud shroud -> Optional.of(new Coat(Coat.Kind.RUBBER));
            default -> Optional.empty();
        };
    }
}
