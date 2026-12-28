package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.existences.BumperParts;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.extended.controls.SteeringCoats;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.glm.model.Finishes;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.forms.Coat;
import melons.innocent.powertrain.existences.AirAndFuel;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.existences.GearboxParts;

/**
 * How the road tractor looks on the road: painted blue, its bumper and its grille bright, its frame and all under it
 * dark; what is closed in its engine, its gearbox and its axles not there.
 */
record TractorLooks() {

    private static final String PAINT = "#2f5d8a";
    private static final String NOSE = "#23282d";
    private static final String BRIGHT = "#c3c8cd";
    private static final String SILVER = "#dfe6ea";
    private static final String LINING = "#9aa7b3";
    private static final String VINYL = "#6a665f";
    private static final String CLOTH = "#b9b3a4";

    /** {@code whole} without what is closed in. */
    Assembled seen(final Assembled whole) {
        final Map<PartAt, Vec3> its = new LinkedHashMap<>();
        whole.placed().forEach((part, at) -> {
            if (!closed(part.part())) {
                its.put(part, at);
            }
        });
        return new Assembled(its, List.of(), List.of());
    }

    private boolean closed(final Part part) {
        return !part.is(new EngineParts.CylinderHeads()) && !part.is(new EngineParts.InlineBlocks())
                && (part.is(new EngineParts.Heads()) || part.is(new EngineParts.Blocks())
                || part.is(new EngineParts.Cranks()) || part.is(new EngineParts.Drives())
                || part.is(new AirAndFuel.Injection())) || part.is(new GearboxParts.GearboxGears())
                || part.is(new GearboxParts.GearboxShafts()) || part.is(new GearboxParts.DryClutches())
                || part.is(new DriveParts.Gearing());
    }

    /** What the parts of {@code built} are seen in. */
    Finishes finishes(final Assembled built) {
        Finishes all = new Finishes();
        for (final PartAt part : built.placed().keySet()) {
            final Optional<Coat> coat = part.part().kind().flatMap(this::coat);
            if (coat.isPresent()) {
                all = all.with(part.part().name(), coat.get());
            }
        }
        return all;
    }

    private Optional<Coat> coat(final Leaf<?> kind) {
        return switch (kind) {
            case BonnetParts.GrilleSurround nose -> painted(NOSE);
            case BonnetParts.Grille grille -> painted(BRIGHT);
            case BumperParts.BumperSkin skin -> painted(BRIGHT);
            case CabParts.MirrorGlass glass -> painted(SILVER);
            case CabParts.ConvexMirror glass -> painted(SILVER);
            case CabParts.DoorHandle handle -> painted(SILVER);
            case CabParts.HandleCup cup -> painted(NOSE);
            case CabParts.MirrorArm arm -> painted(NOSE);
            case CabParts.DoorFrame frame -> painted(LINING);
            case SeatParts.SeatCushion cushion -> painted(VINYL);
            case SeatParts.BackCushion cushion -> painted(VINYL);
            case SeatParts.ArmRest rest -> painted(VINYL);
            case InsideParts.Mattress mattress -> painted(CLOTH);
            default -> switch (kind.parent()) {
                case BonnetParts.Moulded moulded -> painted(PAINT);
                case CabParts.Skins skins -> painted(PAINT);
                case CabParts.Doors doors -> painted(PAINT);
                default -> new SteeringCoats().of(kind);
            };
        };
    }

    private Optional<Coat> painted(final String colour) {
        return Optional.of(new Coat(Coat.Kind.GLOSS_PAINT, colour));
    }
}
