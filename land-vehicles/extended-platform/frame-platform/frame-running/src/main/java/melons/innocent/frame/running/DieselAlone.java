package melons.innocent.frame.running;

import melons.innocent.extended.alone.EngineAlone;
import melons.innocent.extended.alone.Gone;
import melons.innocent.extended.running.Motor;
import melons.innocent.extended.running.Retarder;
import melons.innocent.extended.travel.Posture;
import melons.innocent.frame.diesel.Braking;
import melons.innocent.frame.diesel.DieselBuild;
import melons.innocent.frame.diesel.DieselSoFar;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.glm.existences.EngineParts;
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
    private final Motor motor;
    private final Retarder brake;
    private final DieselVoice voice;

    /** One made to {@code build}, pulling as {@code motor} does. */
    public DieselAlone(final DieselBuild build, final Motor motor) {
        this.six = new DieselSoFar(build);
        this.built = new Assembly(six.platform()).assembled();
        this.moving = built.placed().keySet().stream().filter(p -> six.moves(p.part())).toList();
        this.motor = motor;
        this.brake = new DieselBrake(build, motor.limit()).retarder();
        this.voice = new DieselVoice(build, motor);
    }

    @Override
    public String title() {
        return "The truck's diesel six";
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
        return motor;
    }

    @Override
    public Optional<Retarder> brake() {
        return Optional.of(brake);
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return OptionalDouble.of(voice.boost().apply(facts).boost());
    }

    @Override
    public PistonSpec spec() {
        return voice.spec();
    }

    @Override
    public BlownVoice voice(final long seed) {
        return voice.voice(seed);
    }
}
