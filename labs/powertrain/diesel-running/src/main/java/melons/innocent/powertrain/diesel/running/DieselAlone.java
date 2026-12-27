package melons.innocent.powertrain.diesel.running;

import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.moving.Posture;
import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.alone.Gone;
import melons.innocent.powertrain.diesel.Braking;
import melons.innocent.powertrain.diesel.DieselBuild;
import melons.innocent.powertrain.diesel.DieselSoFar;
import melons.innocent.powertrain.existences.AirAndFuel;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.voices.BlownVoice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Stream;

/**
 * A truck's diesel by itself: all of it that is made ({@link DieselSoFar}), turning as its crank does; pulling as its
 * maker says ({@link DieselMotor}), and held back as its own brake's lobes have it ({@link DieselBrake}); and heard
 * from the same valves and lobes ({@link DieselVoice}). Its turbocharger's wheels stand still, as no gear turns them.
 */
public final class DieselAlone implements EngineAlone<BlownVoice.State> {

    /** Room for its oil pan over the floor. */
    private static final double RAISED = 60;

    private final DieselSoFar six;
    private final Assembled built;
    private final List<PartAt> moving;
    private final DieselRuns runs;

    /** One made to {@code build}, pulling as {@code motor} does. */
    public DieselAlone(final DieselBuild build, final Motor motor) {
        this.six = new DieselSoFar(build);
        this.built = new Assembly(six.platform()).assembled();
        this.moving = built.placed().keySet().stream().filter(p -> six.moves(p.part())).toList();
        this.runs = new DieselRuns(build, motor);
    }

    @Override
    public String title() {
        return runs.title();
    }

    @Override
    public Assembled built() {
        return built;
    }

    @Override
    public double raised() {
        return RAISED;
    }

    @Override
    public boolean closing(final Part part) {
        return part.group() == Group.COVERS || Stream.of(new EngineParts.InlineBlockForDiesel(),
                new EngineParts.CylinderHeadForDiesel(), new EngineParts.CylinderLiner(), new EngineParts.HeadGasket(),
                new EngineParts.CamshaftHousing(), new EngineParts.OilSump(), new EngineParts.FlywheelHousing(),
                new EngineParts.GearPlate(), new AirAndFuel.WaterManifold(),
                new EngineParts.InletManifoldForInline()).anyMatch(part::is);
    }

    /** With half its brake on, on in its front three cylinders, which are every other one it fires. */
    @Override
    public Posture turned(final double degrees, final double braking) {
        final Braking on = new Braking(braking > 0, braking > 0.5);
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        moving.forEach(p -> all.put(p.said(), new Gone(built.at(p), six.moved(p.part(), degrees, on)).placed()));
        return new Posture(all);
    }

    @Override
    public Motor motor() {
        return runs.motor();
    }

    @Override
    public Optional<Retarder> brake() {
        return runs.brake();
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return runs.boost(facts);
    }

    @Override
    public PistonSpec spec() {
        return runs.spec();
    }

    @Override
    public BlownVoice voice(final long seed) {
        return runs.voice(seed);
    }
}
