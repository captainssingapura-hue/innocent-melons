package melons.innocent.tenancies.lettings;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Frame;
import melons.innocent.shophouses.core.Open;
import melons.innocent.shophouses.core.Row;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.core.FastFood;
import melons.innocent.tenancies.core.Flat;
import melons.innocent.tenancies.core.Shop;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Taken;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A map's set-up of what is let where: the standard restaurant is let in rooms of several sizes with nothing told of
 * each but its room, and refused in words where its room is too narrow; two lettings of one unit and one outside its
 * row are refused; a row leaves out exactly the floors within what is let over several storeys; and a row fronting the
 * most along, as everything is made, has its tenancies turned with it, not mirrored, so a board faces the street and
 * reads from its left.
 */
class LettingsTest {

    private final ShopHouse rows = new ShopHouse();
    private final List<Generic> kinds = List.of(rows);
    private final Signage red = new Signage(new Signs.Board("BURGERS", 0.8, 0.1, 0.1));

    private Existence row(final String name, final int bays, final double bay, final int storeys) {
        final Map<Attribute, ValueObject> given = Map.of(rows.row(), new Row(bays, bay, 1_200), rows.storeys(),
                new Storeys(storeys, 420, 360));
        return rows.existence(name, given);
    }

    private Existence row(final String name, final int bays, final int storeys) {
        return row(name, bays, 450, storeys);
    }

    @Test
    void theStandardRestaurantFitsRoomsOfThreeSizesWithNothingToldButItsRoomAndATooNarrowOneIsRefused() {
        final Existence wide = row("wide", 6, 3);
        final FastFood restaurant = new FastFood(red);
        final Lettings three = new Lettings(List.of(new Letting("wide", 0, 3, 0, 2, "three bays, two storeys",
                restaurant), new Letting("wide", 3, 2, 0, 2, "two bays, two storeys", restaurant)));
        assertEquals(List.of(), three.problems(kinds, List.of(wide)));
        final Lettings four = new Lettings(List.of(new Letting("wide", 1, 4, 0, 1, "four bays, one storey",
                restaurant)));
        assertEquals(List.of(), four.problems(kinds, List.of(wide)));
        assertEquals(2, three.let(kinds, List.of(wide)).all().size());
        assertEquals(1, four.let(kinds, List.of(wide)).all().size());
        final Existence narrow = row("narrow", 4, 350, 2);
        final List<String> refused = new Lettings(List.of(new Letting("narrow", 1, 1, 0, 2, "too narrow",
                restaurant))).problems(kinds, List.of(narrow));
        assertEquals(1, refused.size(), String.join("\n", refused));
        assertTrue(refused.getFirst().endsWith("a fast-food restaurant of 2 levels wants a room 5.0 m wide at the"
                + " least, and this one is 3.3 m"), refused.getFirst());
    }

    @Test
    void twoLettingsOfOneUnitAndOneOutsideItsRowAreRefusedInWords() {
        final Existence one = row("the row", 4, 2);
        final List<String> twice = new Lettings(List.of(new Letting("the row", 0, 2, 0, 1, "a shop",
                new Shop(red, false)), new Letting("the row", 1, 0, "another shop", new Shop(red, true))))
                .problems(kinds, List.of(one));
        assertTrue(twice.stream().anyMatch(said -> said.endsWith("take the same unit")), String.join("\n", twice));
        final List<String> outside = new Lettings(List.of(new Letting("the row", 3, 2, 0, 1, "past its end",
                new Shop(red, false)), new Letting("the row", 0, 2, "over its roof", new Flat(false)),
                new Letting("no such row", 0, 0, "nowhere", new Flat(true)))).problems(kinds, List.of(one));
        assertEquals(3, outside.size(), String.join("\n", outside));
        assertTrue(outside.get(0).endsWith("lies outside it, which has 4 divisions and 2 storeys"), outside.get(0));
        assertTrue(outside.get(1).endsWith("lies outside it, which has 4 divisions and 2 storeys"), outside.get(1));
        assertTrue(outside.get(2).endsWith("there is no building to let called no such row"), outside.get(2));
    }

    @Test
    void aRowLeavesOutExactlyTheFloorsWithinWhatIsLetOverSeveralStoreys() {
        final Lettings lettings = new Lettings(List.of(new Letting("the row", 0, 3, 0, 2, "the restaurant",
                new FastFood(red)), new Letting("the row", 3, 0, "a shop", new Shop(red, false)),
                new Letting("the row", 3, 1, "a flat", new Flat(true)), new Letting("the row", 4, 1, 1, 3,
                "a tall one", new FastFood(red))));
        assertEquals(Set.of(new Open.Cell(0, 0), new Open.Cell(1, 0), new Open.Cell(2, 0), new Open.Cell(4, 1),
                new Open.Cell(4, 2)), Set.copyOf(lettings.open("the row").cells()));
        assertEquals(List.of(), lettings.open("another row").cells());
        final Existence opened = lettings.opened(row("the row", 6, 4), kinds);
        final Ask faces = new Ask(opened.id(), rows.faces());
        final Faces built = new Resolver(new Plan(rows.all()), wanted -> Map.of(opened.id(), opened))
                .resolved(List.of(faces)).value(faces, Faces.class).orElseThrow();
        // over the restaurant's ground storey, 4.2 m up, no slab of the row's within its three bays' walls; the bays
        // counted from the street's left, which is the row's most across
        final Spot over = new Spot(675 - 450, 410, 0);
        assertTrue(built.panels().stream().noneMatch(piece -> within(piece.box(), over)), "left out over it");
        final Spot overTheShop = new Spot(675 - 3 * 450 - 225, 410, 0);
        assertTrue(built.panels().stream().anyMatch(piece -> within(piece.box(), overTheShop)), "kept over a shop");
    }

    private boolean within(final Bounds box, final Spot spot) {
        return spot.across() >= box.least().across() && spot.across() <= box.most().across()
                && spot.up() >= box.least().up() && spot.up() <= box.most().up()
                && spot.along() >= box.least().along() && spot.along() <= box.most().along();
    }

    @Test
    void aTenancyIsTurnedWithItsRowSoItsBoardFacesTheStreetAndReadsFromItsLeft() {
        final Existence row = row("the row", 4, 450, 2);
        final Tenants tenants = new Lettings(List.of(new Letting("the row", 0, 0, "the first shop", new Shop(
                new Signage(new Signs.Board("ABCDEF", 0.1, 0.1, 0.1)), false)))).let(kinds, List.of(row));
        final Tenanted shop = tenants.all().getFirst();
        // the street's left of a row, seen from the street at its most along, is its most across
        assertTrue(shop.frame().at().across() > 0, "the street's left bay: " + shop.frame());
        assertEquals(10, shop.frame().at().along(), 1e-9, "its middle, its back wall at its least along: " + shop.frame());
        final Spot ahead = shop.frame().outward(new Spot(0, 0, 100)).minus(shop.frame().at());
        assertEquals(-100, ahead.along(), 1e-9, "its own along runs from the street at the row's most along");
        final Faces faces = tenants.stand().faces(tenants.stand().matrix().stood().getFirst());
        final Frame frame = shop.frame();
        faces.sheets().getFirst().patches().forEach(patch -> assertEquals(1, frame.outward(patch.facings()
                .getFirst()).minus(frame.outward(new Spot(0, 0, 0))).along(), 1e-9, "facing the street"));
        final double first = frame.outward(faces.sheets().getFirst().patches().getFirst().corners().getFirst())
                .across();
        final double last = frame.outward(faces.sheets().getFirst().patches().getLast().corners().getFirst())
                .across();
        assertTrue(first > last, "written from the left as seen from the street, which is the row's most across");
        final Scene scene = tenants.into(new Scene().changes().rooted("the row", new melons.innocent.core.scene
                .Plain(new Bounds(new Spot(-900, 0, -600), new Spot(900, 800, 600))), new Frame())).scene();
        assertEquals(Optional.of(new Path("the first shop")), scene.space(frame.outward(new Spot(0, 150, 0))));
        assertFalse(scene.roots().contains("the first shop"));
    }

    @Test
    void whatDoesNothingSpeaksForItsUnitsAndLeavesTheRowAsItIsWhereATenantFitsItsOwnOut() {
        final Existence row = row("the row", 4, 2);
        final Lettings lettings = new Lettings(List.of(new Letting("the row", 0, 2, 0, 2, "left as it is"),
                new Letting("the row", 2, 2, 0, 2, "a restaurant", new FastFood(red))));
        assertEquals(List.of(), lettings.problems(kinds, List.of(row)));
        assertEquals(1, lettings.let(kinds, List.of(row)).all().size(), "no tenancy where nothing is done");
        assertEquals(Set.of(new Open.Cell(2, 0), new Open.Cell(3, 0)), Set.copyOf(lettings.open("the row").cells()),
                "a floor left out only under the restaurant's upper storey");
        assertEquals(Set.of(new Taken.At(2, 0), new Taken.At(2, 1), new Taken.At(3, 0), new Taken.At(3, 1)), Set
                .copyOf(lettings.taken("the row").units()), "and only its own fronts");
        final List<String> twice = new Lettings(List.of(new Letting("the row", 0, 1, 0, 1, "left as it is"),
                new Letting("the row", 0, 0, "a shop", new Shop(red, false)))).problems(kinds, List.of(row));
        assertEquals(1, twice.size(), "its units are spoken for: " + twice);
    }
}
