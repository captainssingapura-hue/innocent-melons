package melons.innocent.powertrain.petrol.running;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.alone.Burning;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineInternals;
import melons.innocent.powertrain.petrol.Firing;

import java.util.List;
import java.util.stream.Stream;

/**
 * An engine's charges as they burn: each from its piston's crown up its bore and filling its head's chamber, bright as
 * it fires and dying down as the piston goes down.
 */
final class Charges {

    /** How far the crank turns while one burns, in degrees; a picture's, not a measurement. */
    private static final double BURNS = 100;

    private final EngineInternals inside;
    private final Firing firing;
    private final Mat4 standing;
    /** A drum a unit round and high, up, for what is in the bore; and a chamber filled. */
    private final Mesh drum = new Shapes(24).drum(new Vec3(0, 0, 0), new Vec3(0, 1, 0), 1);
    private final Mesh chamber;

    /** Those of the engine {@code figures} make, its block standing at {@code block}. */
    Charges(final EngineFigures figures, final Vec3 block) {
        this.inside = new EngineInternals(figures);
        this.firing = new Firing(figures);
        this.standing = new Mat4(block);
        this.chamber = inside.flame();
    }

    /** Those burning with the crank turned {@code degrees} on from rest. */
    List<Burning> burning(final double degrees) {
        return firing.order().stream().filter(n -> since(n, degrees) < BURNS).flatMap(n -> one(n, degrees)).toList();
    }

    private double since(final int n, final double degrees) {
        return firing.since(firing.bank(n), firing.k(n), degrees);
    }

    /** Cylinder {@code n}'s, in its bore and over it. */
    private Stream<Burning> one(final int n, final double degrees) {
        final double left = 1 - since(n, degrees) / BURNS;
        final int bank = firing.bank(n);
        final int k = firing.k(n);
        return Stream.of(new Burning(drum, standing.times(inside.chamber(bank, k, degrees)), left * left),
                new Burning(chamber, standing.times(inside.frame(bank, k)), left * left));
    }
}
