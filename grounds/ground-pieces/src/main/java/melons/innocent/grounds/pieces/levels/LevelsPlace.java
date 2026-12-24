package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Within;

/**
 * A piece of land on the card at two levels, whatever stands on it standing where it stands on the finest: the place of
 * all that is on it, handed over without its ground, with the ground drawn here. What stands on it does not slide with
 * the ground, so on the plainer level it may stand a little over it or in it.
 */
public final class LevelsPlace extends Within {

    private final Card card;
    private final Relief land;
    private final Grid grid;
    private final Change change;
    private final Setting setting;
    private final LevelLooks looks;
    private LevelsDrawn drawn;

    /** {@code land}'s ground within {@code standing}, all else that is of it, going from level to level as said. */
    public LevelsPlace(final Card card, final Laid laid, final Relief land, final Place standing, final Change change,
                       final Setting setting) {
        super(standing);
        this.card = card;
        this.land = land;
        this.change = change;
        this.setting = setting;
        this.grid = new Grid(land);
        this.looks = new LevelLooks(card, laid, grid);
        this.drawn = made();
    }

    private LevelsDrawn made() {
        return new LevelsDrawn(card, looks, land, grid, change, setting);
    }

    @Override
    public void begun(final Camera camera) {
        super.begun(camera);
        // another plainer level is another height for every point to know: all of it is made and sent again
        if (drawn.ratio() != setting.ratio()) {
            drawn.close();
            drawn = made();
        }
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        drawn.drawn(pass, camera);
        super.drawn(pass, camera);
    }

    @Override
    public String said() {
        return change.said() + ": " + setting.said() + "\n" + drawn.said() + "\n" + super.said();
    }

    @Override
    public void close() {
        drawn.close();
        looks.close();
        super.close();
    }
}
