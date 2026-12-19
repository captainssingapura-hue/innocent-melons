package melons.innocent.shophouses.walk;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Fronts;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Units;
import melons.innocent.towers.core.Bearings;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A row of shop houses is its structure alone: its shear walls between bays run in segments that leave its front open
 * and do not run its whole depth, and it has no glass, no board and no name; it offers a unit to each bay and storey;
 * and a row that fronts toward the most along is the usual row in a mirror, front for back, borne under its walls
 * wherever they are.
 */
class RowStructureTest {

    private final ShopHouse kind = new ShopHouse();

    private <V extends ValueObject> V asked(final Fronts fronts, final Attribute what, final Class<V> as) {
        final Existence row = kind.existence("a row fronting " + fronts, Map.of(kind.fronts(), fronts));
        final Ask ask = new Ask(row.id(), what);
        return new Resolver(new Plan(kind.all()), wanted -> Map.of(row.id(), row)).resolved(List.of(ask)).value(ask,
                as).orElseThrow();
    }

    private Bounds mirrored(final Bounds box) {
        return new Bounds(new Spot(box.least().across(), box.least().up(), -box.most().along()), new Spot(
                box.most().across(), box.most().up(), -box.least().along()));
    }

    @Test
    void itsShearWallsBetweenBaysRunInSegmentsNotItsWholeDepthAndItHasNoGlassNoBoardAndNoName() {
        final Faces faces = asked(new Fronts.TowardLess(), kind.faces(), Faces.class);
        assertTrue(faces.sheets().isEmpty(), "no name written anywhere");
        assertTrue(faces.panels().stream().noneMatch(piece -> piece.cover().material() instanceof Materials.Glass
                || piece.cover().material() instanceof Materials.GlossPaint), "no glass and no board");
        // the walls on the line between the first two bays, 4.5 m from the row's least across
        final List<Bounds> onTheLine = faces.panels().stream().map(Panel::box).filter(box -> box.least().across()
                == -900 - 10 && box.most().up() <= 400 && box.least().up() >= 0).toList();
        assertEquals(2, onTheLine.size(), "two segments with an opening between: " + onTheLine);
        onTheLine.forEach(wall -> assertTrue(wall.most().along() - wall.least().along() < 1_200 - 20 - 250,
                "not the whole depth: " + wall));
        assertTrue(onTheLine.stream().allMatch(wall -> wall.least().along() >= -600 + 250), "the front left open");
        final Units units = asked(new Fronts.TowardLess(), kind.units(), Units.class);
        assertEquals(6 * 4, units.all().size());
        assertEquals(6, units.bays());
        assertEquals(4, units.storeys());
    }

    @Test
    void itsPiecesAreTheUsualRowsInAMirrorAndItIsBorneUnderItsWallsWhereverTheyAre() {
        final Faces usual = asked(new Fronts.TowardLess(), kind.faces(), Faces.class);
        final Faces other = asked(new Fronts.TowardMore(), kind.faces(), Faces.class);
        final Set<Panel> mirrored = usual.panels().stream().map(piece -> new Panel(mirrored(piece.box()),
                piece.cover())).collect(Collectors.toSet());
        assertEquals(mirrored, Set.copyOf(other.panels()));
        final Bearings usually = asked(new Fronts.TowardLess(), kind.bears(), Bearings.class);
        final Bearings otherwise = asked(new Fronts.TowardMore(), kind.bears(), Bearings.class);
        assertEquals(usually.feet().stream().map(this::mirrored).collect(Collectors.toSet()),
                Set.copyOf(otherwise.feet()));
        // a strip under each segment of the five walls between bays, the two end walls and the back
        assertEquals(5 * 2 + 2 + 1, usually.feet().size());
        final Units units = asked(new Fronts.TowardMore(), kind.units(), Units.class);
        assertTrue(units.mirrored());
        final Units.Unit left = units.all().stream().filter(unit -> unit.bay() == 0 && unit.storey() == 0)
                .findFirst().orElseThrow();
        assertTrue(left.room().least().across() > 0, "the street's left of a mirrored row is its most across");
    }
}
