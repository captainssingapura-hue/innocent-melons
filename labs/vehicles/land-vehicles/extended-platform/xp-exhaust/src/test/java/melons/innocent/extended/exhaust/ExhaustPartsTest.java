package melons.innocent.extended.exhaust;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.BandJoint;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What takes burnt gas away, each part to its own figures: closed, of a kind, facing out, and as big as it is said. */
class ExhaustPartsTest {

    private static final Vec3 BACK = new Vec3(0, 0, -1);
    private static final BandJoint JOINT = new BandJoint(5.8, 0.6, new Spot(1.6, 0.25), new Spot(0.4, 4.6), 48,
            new Made(Material.STEEL, true));
    private final ExhaustBellows bellows = new ExhaustBellows("bellows", new Flange(new Vec3(0, 100, 0), BACK), 24, 5,
            0.1, new ExhaustBellows.Folds(10, 6, 3), JOINT);
    private final ExhaustPipe pipe = new ExhaustPipe("pipe", List.of(new Vec3(0, 0, 0), new Vec3(0, 0, -50),
            new Vec3(50, 0, -50)), 5, 0.2, 10, JOINT, false);
    private final GasCleaner cleaner = new GasCleaner("box", new Vec3(80, 60, -130), new CleanerSize(40, 60, 60, 6, 0.3,
            new Spot(15, 0.7), new Spot(50, 16), 30, List.of(new Vec3(-20, 50, 0), new Vec3(0, 50, 0),
            new Vec3(0, 25, 0)), List.of(new Vec3(-20, 0, -38), new Vec3(-20, 0, -50))),
            new GasCleaner.Joined(5, 0.2, 10, JOINT), new GasCleaner.Joined(5, 0.2, 10, JOINT));

    @Test
    void everyOneClosedOfAKindAndFacingOut() {
        for (final Part part : List.of(bellows.part(), cleaner.part(), pipe.part(new ServiceParts.Downpipe(),
                Collections.emptyMap()))) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        }
        cleaner.meshes().forEach(m -> assertTrue(new Weighing().volume(m) > 0));
    }

    @Test
    void theBellowsAsLongAsItIsSaidAndOnTheWayItBegan() {
        assertEquals(0, bellows.to().at().minus(new Vec3(0, 100, -24)).length(), 1e-9);
        final Part part = bellows.part();
        assertEquals(24, part.point(ExhaustPipe.TO).at().minus(part.point(ExhaustPipe.FROM).at()).length(), 1e-9);
    }

    /** Two runs of 50 cut 10 short each by a quarter turn. */
    @Test
    void aPipeAsLongAsItsRunsAndItsBend() {
        assertEquals(80 + 5 * Math.PI, pipe.length(), 0.05);
        assertEquals(1, pipe.ends().x(), 1e-9);
    }

    /** Its ears as far apart as it is long and they are thick, and nearly all of its size room. */
    @Test
    void theBoxHeldAtItsEndsAndItsGasThroughIt() {
        final Part part = cleaner.part();
        assertEquals(82, part.point(GasCleaner.FRONT).at().minus(part.point(GasCleaner.REAR).at()).z(), 1e-9);
        assertEquals(1, cleaner.inlet().way().x(), 1e-9);
        assertEquals(-1, cleaner.outlet().way().z(), 1e-9);
        assertTrue(cleaner.room() > 0.85 * 80 * 60 * 60 && cleaner.room() < 80 * 60 * 60, "" + cleaner.room());
    }
}
