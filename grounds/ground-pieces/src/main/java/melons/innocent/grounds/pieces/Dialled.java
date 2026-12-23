package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.grounds.walk.Reach;
import melons.innocent.grounds.walk.WoodsShown;
import melons.innocent.grounds.works.Opened;
import melons.innocent.houses.walk.Shown;

/**
 * A technique a map already has: the piece drawn as a map draws its land, its trees and its roofs shown in one of the
 * ways the map's own window offers.
 *
 * @param name  what it is called where a run is told of it
 * @param said  what it is called where it is chosen
 * @param woods how its trees are shown
 * @param roofs how its roofs' tiles are
 * @param reach how far off what is of the land is drawn as it is
 */
record Dialled(String name, String said, WoodsShown woods, Shown roofs, Reach reach) implements Technique {

    @Override
    public Place place(final Opened piece, final Card card, final Laid laid) {
        final Place place = piece.place(card, laid, reach);
        for (final Dial dial : place.dials()) {
            // a piece with no trees, or no houses, has no such list
            if (dial.name().equals("Woods")) {
                dial.set(woods.ordinal());
            } else if (dial.name().equals("Roofs' tiles")) {
                dial.set(roofs.ordinal());
            }
        }
        return place;
    }
}
