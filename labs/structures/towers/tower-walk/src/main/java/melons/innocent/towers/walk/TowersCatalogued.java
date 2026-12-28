package melons.innocent.towers.walk;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Tower;

import java.util.List;

/** The generic tower, for the catalogue: its panes, one by one, whole, crushed or gone. */
public record TowersCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        final StoodAlone tower = new StoodAlone(new Tower());
        return List.of(tower.in(new Entry("office tower", new Buildings.OfficeTower(),
                "Offices stacked, reached by lifts from a lobby, behind a wall of glass.")).giving(Gives.STATES,
                        Umbrella.class, tower::umbrella));
    }
}
