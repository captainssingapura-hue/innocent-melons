package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Signs;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Each style of sign built on a shop's front and on the restaurant's: within its room or standing before its front no
 * further than its style says, into nothing kept, met only where it projects, and its lettering facing the street.
 */
class SignsTest {

    private final Colour red = new Colour(0.8, 0.06, 0.08);
    private final Colour white = new Colour(1, 1, 1);
    private final Colour dark = new Colour(0.1, 0.1, 0.1);
    private final Wording wording = new Wording("Lucky Deer coffee", "瑞鹿咖啡");
    private final Projecting disc = new Projecting.Disc("LD", new Colour(0.1, 0.3, 0.7), white);

    private List<Signage> styles() {
        return List.of(new Signage(new Signs.Board("PLAIN", 0.8, 0.1, 0.1)),
                new Signage(new Sign.LitBox(wording, red, white, white, dark)),
                new Signage(new Sign.StandOff(wording, white, white, new Colour(0.7, 0.38, 0.25), true), disc),
                new Signage(new Sign.StandOff(new Wording("Kotti Coffee"), red, red, white, false)),
                new Signage(new Sign.LitBox(new Wording("KFG", "肯德吉"), red, white, white, dark), disc));
    }

    private Renovation shop(final Signage signage) {
        final Tenancy kind = new Tenancy();
        final Map<Attribute, ValueObject> given = new Shop(signage, false).given(kind, new Room(new Bounds(new Spot(
                -225, 0, -600), new Spot(225, 400, 600))), new Kept(List.of()), new Levels(List.of(0.0)));
        return kind.renovation(given::get);
    }

    private Renovation restaurant(final Signage signage) {
        final Restaurant restaurant = new Restaurant(new Tenancy(), new FastFood(signage));
        return restaurant.renovation(restaurant.stair());
    }

    @Test
    void everyStyleOnAShopAndOnTheRestaurantIsBuiltWithNothingWrong() {
        for (final Signage signage : styles()) {
            assertEquals(List.of(), shop(signage).problems(), signage.said());
            assertEquals(List.of(), restaurant(signage).problems(), signage.said());
        }
    }

    @Test
    void whatIsDrawnOfASignLiesWithinItsRoomOrBeforeItsFrontNoFurtherThanItsStyleSays() {
        for (final Signage signage : styles()) {
            for (final Renovation renovation : List.of(shop(signage), restaurant(signage))) {
                final Bounds room = renovation.room().box();
                for (final Sheet sheet : renovation.faces().sheets()) {
                    for (final Patch patch : sheet.patches()) {
                        for (final Spot corner : patch.corners()) {
                            assertTrue(corner.across() >= room.least().across() - 1e-6
                                    && corner.across() <= room.most().across() + 1e-6
                                    && corner.up() >= room.least().up() && corner.up() <= room.most().up()
                                    && corner.along() <= room.most().along()
                                    && corner.along() >= room.least().along() - signage.proud() - 1e-6,
                                    signage.said() + " at " + corner);
                        }
                    }
                }
                for (final Bounds kept : renovation.kept().all()) {
                    renovation.faces().sheets().forEach(sheet -> sheet.patches().forEach(patch -> patch.corners()
                            .forEach(corner -> assertFalse(inside(corner, kept), signage.said() + " in " + kept))));
                }
            }
        }
    }

    private boolean inside(final Spot spot, final Bounds box) {
        final double hair = 0.01;
        return spot.across() > box.least().across() + hair && spot.across() < box.most().across() - hair
                && spot.up() > box.least().up() + hair && spot.up() < box.most().up() - hair
                && spot.along() > box.least().along() + hair && spot.along() < box.most().along() - hair;
    }

    @Test
    void onlyAProjectingSignsDiscAndBracketAreMetAndTheRestIsDrawnOnly() {
        final Signage lit = new Signage(new Sign.LitBox(wording, red, white, white, dark));
        final Signage projecting = new Signage(lit.sign(), disc);
        final Signage plain = new Signage(new Signs.Board("", 0.9, 0.9, 0.86));
        final int bare = restaurant(plain).faces().panels().size();
        assertEquals(bare - 1, restaurant(lit).faces().panels().size(), "no board, and nothing of the lit box");
        assertEquals(bare + 3, restaurant(projecting).faces().panels().size(), "an arm, two links and the disc");
        assertTrue(restaurant(projecting).faces().sheets().size() > restaurant(lit).faces().sheets().size());
    }

    @Test
    void theMainLinesFacesComeFirstAndFaceTheStreet() {
        for (final Signage signage : styles()) {
            final Sheet first = shop(signage).faces().sheets().getFirst();
            assertFalse(first.patches().isEmpty(), signage.said());
            first.patches().forEach(patch -> assertEquals(new Spot(0, 0, -1), patch.facings().getFirst()));
            final double left = first.patches().getFirst().corners().getFirst().across();
            final double right = first.patches().getLast().corners().getFirst().across();
            assertTrue(left < right, signage.said() + " reads from its left");
        }
    }

    @Test
    void aDiscsLettersAreOnBothItsFacesSquareToTheFront() {
        final Faces faces = shop(new Signage(new Sign.LitBox(wording, red, white, white, dark), disc)).faces();
        final List<Spot> facings = faces.sheets().stream().flatMap(sheet -> sheet.patches().stream()).map(patch ->
                patch.facings().getFirst()).filter(way -> Math.abs(way.across()) > 0.99).distinct().toList();
        assertTrue(facings.contains(new Spot(1, 0, 0)) && facings.contains(new Spot(-1, 0, 0)), "" + facings);
    }
}
