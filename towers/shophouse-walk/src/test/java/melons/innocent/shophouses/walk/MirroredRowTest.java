package melons.innocent.shophouses.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Fronts;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.towers.core.Bearings;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A row of shop houses that fronts toward the most along is the usual row in a mirror, front for back, its back wall
 * borne at its least along; and the names on its boards still face the street and are written from the street's left
 * to its right, so they read rightly from either side.
 */
class MirroredRowTest {

    private final ShopHouse kind = new ShopHouse();
    private final Signs.Named names = new Signs.Named(List.of(new Signs.Board("FIRST", 0.1, 0.1, 0.1),
            new Signs.Board("SECOND", 0.9, 0.9, 0.9), new Signs.Board("LAST", 0.8, 0.1, 0.1)));

    private <V extends ValueObject> V asked(final Fronts fronts, final Signs signs, final Attribute what,
                                            final Class<V> as) {
        final Existence row = kind.existence("a row fronting " + fronts, Map.of(kind.fronts(), fronts,
                kind.signs(), signs));
        final Ask ask = new Ask(row.id(), what);
        return new Resolver(new Plan(kind.all()), wanted -> Map.of(row.id(), row)).resolved(List.of(ask)).value(ask,
                as).orElseThrow();
    }

    private Bounds mirrored(final Bounds box) {
        return new Bounds(new Spot(box.least().across(), box.least().up(), -box.most().along()), new Spot(
                box.most().across(), box.most().up(), -box.least().along()));
    }

    private double middle(final Sheet sheet) {
        return sheet.patches().stream().flatMap(patch -> patch.corners().stream()).mapToDouble(Spot::across)
                .average().orElseThrow();
    }

    @Test
    void itsPiecesAreTheUsualRowsInAMirrorAndItIsBorneUnderItsBackWhereverThatIs() {
        final Faces usual = asked(new Fronts.TowardLess(), new Signs.Boards(), kind.faces(), Faces.class);
        final Faces other = asked(new Fronts.TowardMore(), new Signs.Boards(), kind.faces(), Faces.class);
        final Set<Panel> mirrored = usual.panels().stream().map(piece -> new Panel(mirrored(piece.box()),
                piece.cover())).collect(Collectors.toSet());
        assertEquals(mirrored, Set.copyOf(other.panels()));
        final Bearings usually = asked(new Fronts.TowardLess(), new Signs.Boards(), kind.bears(), Bearings.class);
        final Bearings otherwise = asked(new Fronts.TowardMore(), new Signs.Boards(), kind.bears(), Bearings.class);
        assertEquals(usually.feet().stream().map(this::mirrored).collect(Collectors.toSet()),
                Set.copyOf(otherwise.feet()));
    }

    @Test
    void itsNamesFaceTheStreetAndAreWrittenFromTheStreetsLeftEitherWay() {
        final Faces usual = asked(new Fronts.TowardLess(), names, kind.faces(), Faces.class);
        final Faces other = asked(new Fronts.TowardMore(), names, kind.faces(), Faces.class);
        assertEquals(3, usual.sheets().size(), "a name to each of the first three shops");
        assertEquals(3, other.sheets().size());
        usual.sheets().forEach(sheet -> sheet.patches().forEach(patch -> assertEquals(-1,
                patch.facings().getFirst().along(), 1e-9)));
        other.sheets().forEach(sheet -> sheet.patches().forEach(patch -> assertEquals(1,
                patch.facings().getFirst().along(), 1e-9)));
        // seen from the front, the street's left is the least across of a usual row and the most of a mirrored one
        assertTrue(middle(usual.sheets().get(0)) < middle(usual.sheets().get(2)));
        assertTrue(middle(other.sheets().get(0)) > middle(other.sheets().get(2)));
        // and the first letter of a name is on the street's left of its last
        final Sheet first = other.sheets().getFirst();
        assertTrue(first.patches().getFirst().corners().getFirst().across() > first.patches().getLast().corners()
                .getFirst().across(), "written from the left as seen from before the mirrored row");
    }
}
