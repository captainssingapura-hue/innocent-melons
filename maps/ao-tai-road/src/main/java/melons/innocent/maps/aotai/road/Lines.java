package melons.innocent.maps.aotai.road;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import melons.innocent.maps.land.Layer;
import melons.innocent.maps.land.Sheet;

import java.util.List;

/**
 * The carriageways on the map, each where it is specified to go: in one colour where it is on a bridge, in another
 * where it lies on the ground, in a third where it is cut in.
 *
 * @param decks them, against the land
 */
record Lines(List<Deck> decks) implements Layer {

    static final double BRIDGED = 5;
    static final double CUT = -3;
    private static final Color BRIDGE = Color.web("#d1480f");
    private static final Color GROUND = Color.web("#4a3aa8");
    private static final Color CUTTING = Color.web("#111111");
    private static final double WIDE = 3;
    private static final double EDGE = 5.5;

    Lines {
        decks = List.copyOf(decks);
    }

    @Override
    public String name() {
        return "Carriageways";
    }

    @Override
    public void draw(final Sheet sheet) {
        for (final Deck deck : decks) {
            drawn(sheet, deck, EDGE, false);
        }
        for (final Deck deck : decks) {
            drawn(sheet, deck, WIDE, true);
        }
    }

    private void drawn(final Sheet sheet, final Deck deck, final double wide, final boolean inked) {
        final GraphicsContext g = sheet.on();
        g.setLineWidth(wide);
        for (int k = 1; k < deck.stops().size(); k++) {
            final Deck.Stop from = deck.stops().get(k - 1);
            final Deck.Stop to = deck.stops().get(k);
            g.setStroke(!inked ? Color.WHITE : to.over() > BRIDGED ? BRIDGE : to.over() < CUT ? CUTTING : GROUND);
            g.strokeLine(sheet.across(from.x()), sheet.down(from.z()), sheet.across(to.x()), sheet.down(to.z()));
        }
    }
}
