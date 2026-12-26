package melons.innocent.furniture;

import com.example.fxsuite.texture.materials.Glowing;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Shining;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Blocks;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A street lamp as an existence: its faces worked out from how it stands alone; one face of the lab's luminaire, facing
 * down under its head, which is its light; and its post, arm and head solid, the face that glows not.
 */
class StreetLampTest {

    private final StreetLamp kind = new StreetLamp();

    private Resolved resolved(final Existence one) {
        return new Resolver(new Plan(kind.all()), wanted -> wanted.contains(one.id()) ? Map.of(one.id(), one)
                : Map.of()).resolved(List.of(new Ask(one.id(), kind.faces()), new Ask(one.id(), kind.solid())));
    }

    @Test
    void itsPlanHasNoGapAndItsFacesAreWorkedOutFromHowItStandsAlone() {
        assertEquals(List.of(), new Plan(kind.all()).problems());
        final Existence one = kind.one("a lamp", 1);
        final Resolved resolved = resolved(one);
        assertEquals(List.of(), resolved.problems());
        final Faces faces = resolved.value(new Ask(one.id(), kind.faces()), Faces.class).orElseThrow();
        assertEquals(3, faces.panels().size(), "a post, an arm and a head");
        assertEquals(1, faces.sheets().size(), "the face that glows");
    }

    @Test
    void itsLightIsOneFaceOfTheLuminaireSixMetresUpOverWhereItsHeadReachesFacingDown() {
        final Existence one = kind.one("a lamp", -1);
        final Faces faces = resolved(one).value(new Ask(one.id(), kind.faces()), Faces.class).orElseThrow();
        final List<Shining> shining = faces.shining(material -> material.answer(Glowing.class).isPresent());
        assertEquals(1, shining.size());
        final Shining light = shining.getFirst();
        assertEquals(new Materials.Luminaire(), light.cover().material());
        assertEquals(600, light.middle().up(), 1, "six metres up");
        assertEquals(-150, light.middle().along(), 1e-9, "over where its head reaches");
        assertEquals(0, light.middle().across(), 1e-9);
        final double area = light.across().length() * light.up().length() * 4;
        assertEquals(1_800, area, 1, "60 by 30 cm");
        assertTrue(light.across().cross(light.up()).up() < 0, "facing down");
    }

    @Test
    void itsPostArmAndHeadAreSolidAndTheFaceThatGlowsIsNot() {
        final Existence one = kind.one("a lamp", 1);
        final Blocks solid = resolved(one).value(new Ask(one.id(), kind.solid()), Blocks.class).orElseThrow();
        assertEquals(3, solid.all().size());
        final Bounds post = solid.all().getFirst();
        assertEquals(0, post.least().up(), 1e-9, "its foot on what it stands on");
        assertTrue(post.most().up() > 600 && post.most().across() - post.least().across() <= 16,
                "a slender post up past its head");
    }

    @Test
    void aPostStandsUpReachesOutNoLessThanNothingAndOneWayOrTheOtherAlong() {
        assertThrows(IllegalArgumentException.class, () -> new Post(0, 150, 1));
        assertThrows(IllegalArgumentException.class, () -> new Post(600, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Post(600, 150, 0.5));
    }
}
