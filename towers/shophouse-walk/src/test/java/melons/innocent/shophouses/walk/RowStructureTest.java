package melons.innocent.shophouses.walk;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Units;
import melons.innocent.towers.core.Bearings;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A row of shop houses is its structure alone: its shear walls between bays run in segments that leave its front open
 * and do not run its whole depth, and it has no glass, no board and no name; it offers a unit to each bay and storey;
 * and it fronts the most along, as everything is made, turned and not mirrored, borne under its walls wherever they
 * are.
 */
class RowStructureTest {

    private final ShopHouse kind = new ShopHouse();

    private <V extends ValueObject> V asked(final Attribute what, final Class<V> as) {
        final Existence row = kind.existence("a row", Map.of());
        final Ask ask = new Ask(row.id(), what);
        return new Resolver(new Plan(kind.all()), wanted -> Map.of(row.id(), row)).resolved(List.of(ask)).value(ask,
                as).orElseThrow();
    }

    @Test
    void itsShearWallsBetweenBaysRunInSegmentsNotItsWholeDepthAndItHasNoGlassNoBoardAndNoName() {
        final Faces faces = asked(kind.faces(), Faces.class);
        assertTrue(faces.sheets().isEmpty(), "no name written anywhere");
        assertTrue(faces.panels().stream().noneMatch(piece -> piece.cover().material() instanceof Materials.Glass
                || piece.cover().material() instanceof Materials.GlossPaint), "no glass and no board");
        // the walls on the line between the first two bays from the street's left, 4.5 m from the row's most across
        final List<Bounds> onTheLine = faces.panels().stream().map(piece -> piece.box()).filter(box -> box.least()
                .across() == 900 - 10 && box.most().up() <= 400 && box.least().up() >= 0).toList();
        assertEquals(2, onTheLine.size(), "two segments with an opening between: " + onTheLine);
        onTheLine.forEach(wall -> assertTrue(wall.most().along() - wall.least().along() < 1_200 - 20 - 250,
                "not the whole depth: " + wall));
        assertTrue(onTheLine.stream().allMatch(wall -> wall.most().along() <= 600 - 250), "the front left open");
        final Units units = asked(kind.units(), Units.class);
        assertEquals(6 * 4, units.all().size());
        assertEquals(6, units.bays());
        assertEquals(4, units.storeys());
    }

    @Test
    void itFrontsTheMostAlongTurnedNotMirroredAndIsBorneUnderItsWallsWhereverTheyAre() {
        final Bearings bears = asked(kind.bears(), Bearings.class);
        // a strip under each segment of the five walls between bays, the two end walls and the back
        assertEquals(5 * 2 + 2 + 1, bears.feet().size());
        assertTrue(bears.feet().stream().anyMatch(foot -> foot.least().along() == -600 && foot.most().along() == -580
                && foot.least().across() == -1_350 && foot.most().across() == 1_350),
                "its back wall at its least along");
        final Units units = asked(kind.units(), Units.class);
        final Units.Unit left = units.all().stream().filter(unit -> unit.bay() == 0 && unit.storey() == 0)
                .findFirst().orElseThrow();
        assertTrue(left.room().least().across() > 0, "the street's left, seen from the street, is its most across");
        assertEquals(600, left.room().most().along(), "its shopfront at its most along: " + left.room());
        final Units.Unit right = units.all().stream().filter(unit -> unit.bay() == 5 && unit.storey() == 0)
                .findFirst().orElseThrow();
        assertEquals(-left.room().most().across(), right.room().least().across(), 1e-9, "turned about its middle");
    }
}
