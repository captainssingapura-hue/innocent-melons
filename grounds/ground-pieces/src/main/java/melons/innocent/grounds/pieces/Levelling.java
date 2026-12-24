package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.grounds.pieces.levels.Change;
import melons.innocent.grounds.pieces.levels.LevelsPlace;
import melons.innocent.grounds.pieces.levels.Setting;
import melons.innocent.grounds.walk.Reach;
import melons.innocent.grounds.walk.WoodsShown;
import melons.innocent.grounds.works.Opened;
import melons.innocent.houses.walk.Shown;

/**
 * A technique for the ground itself: the piece's land at two levels, fine near the eye and plainer further off, going
 * from one to the other in one of several ways; and whatever is on it as it truly is.
 *
 * @param change  how it goes from one level to the other
 * @param setting where it does, and how much plainer the plainer level is: shared by all that are shown beside it
 */
record Levelling(Change change, Setting setting) implements Technique {

    @Override
    public String name() {
        return change.title();
    }

    @Override
    public String said() {
        return change.said();
    }

    @Override
    public Place place(final Opened piece, final Card card, final Laid laid) {
        final Place standing = new Dialled(name(), said(), WoodsShown.REAL, Shown.REAL, new Reach(Techniques.EVERYWHERE)
                .groundless()).place(piece, card, laid);
        return new LevelsPlace(card, laid, piece.composed().sited().relief(), standing, change, setting);
    }
}
