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
import melons.innocent.shophouses.core.Open;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Taken;
import melons.innocent.shophouses.core.Units;
import melons.innocent.towers.core.Bearings;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A row of shop houses is its structure and its own fronts: its shear walls between bays run in segments that leave
 * its front open and do not run its whole depth; each unit has the row's own front, a shopfront on the ground and a
 * window over it, but where a tenant fits it out, and there is a window to each bay in its back wall whatever is let; it
 * has no board and no name; it offers a unit to each bay and storey;
 * and it fronts the most along, as everything is made, turned and not mirrored, borne under its walls wherever they
 * are.
 */
class RowStructureTest {

    private final ShopHouse kind = new ShopHouse();

    private <V extends ValueObject> V asked(final Attribute what, final Class<V> as) {
        return asked(new Taken(List.of()), what, as);
    }

    private <V extends ValueObject> V asked(final Taken taken, final Attribute what, final Class<V> as) {
        final Existence row = kind.existence("a row", Map.of(kind.taken(), taken));
        final Ask ask = new Ask(row.id(), what);
        return new Resolver(new Plan(kind.all()), wanted -> Map.of(row.id(), row)).resolved(List.of(ask)).value(ask,
                as).orElseThrow();
    }

    @Test
    void itsShearWallsBetweenBaysRunInSegmentsNotItsWholeDepthAndItHasNoBoardAndNoName() {
        final Faces faces = asked(kind.faces(), Faces.class);
        assertTrue(faces.sheets().isEmpty(), "no name written anywhere");
        assertTrue(faces.panels().stream().noneMatch(piece -> piece.cover().material() instanceof Materials
                .GlossPaint), "no board");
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
    void eachUnitHasTheRowsOwnFrontButWhereATenantFitsItOutAndItsBackWindowsWhateverIsLet() {
        final List<Bounds> own = glass(asked(kind.faces(), Faces.class));
        // six bays, a pane to each unit's front on each of four storeys and to each bay's back window
        assertEquals(6 * 4 * 2, own.size());
        assertEquals(6 * 4, own.stream().filter(pane -> pane.least().along() > 500).count(),
                "its fronts, at its most along");
        assertEquals(6 * 4, own.stream().filter(pane -> pane.most().along() < -500).count(), "its back windows");
        final List<Open.Cell> all = new java.util.ArrayList<>();
        for (int bay = 0; bay < 6; bay++) {
            for (int storey = 0; storey < 4; storey++) {
                all.add(new Open.Cell(bay, storey));
            }
        }
        final List<Bounds> fitted = glass(asked(new Taken(all), kind.faces(), Faces.class));
        assertEquals(6 * 4, fitted.size(), "every front fitted out by a tenant, its back windows its own");
        assertTrue(fitted.stream().allMatch(pane -> pane.most().along() < -500));
        // the first shop from the street's left let: its front alone left out
        final List<Bounds> one = glass(asked(new Taken(List.of(new Open.Cell(0, 0))), kind.faces(), Faces.class));
        assertEquals(6 * 4 * 2 - 1, one.size());
        assertTrue(one.stream().noneMatch(pane -> pane.least().along() > 500 && pane.least().across() > 900
                && pane.most().up() < 420), "not at its most across, on the ground");
    }

    private List<Bounds> glass(final Faces faces) {
        return faces.panels().stream().filter(piece -> piece.cover().material() instanceof Materials.Glass).map(
                piece -> piece.box()).toList();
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
