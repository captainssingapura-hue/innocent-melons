package melons.innocent.building.scenes;

import com.example.fxsuite.texture.materials.Surfaced;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.lifts.linings.Clad;
import melons.innocent.lifts.linings.Lined;
import melons.innocent.lifts.scene.BankInScene;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Well;
import melons.innocent.testkit.umbrella.Subject;
import melons.innocent.testkit.umbrella.Worn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Lifts put in the wells that a building offers, whatever building it is: in each a bank of such as it wants, attached
 * to the building, with what moves it and what it is drawn as. Where a well can have none, it says why.
 *
 * @param wells the wells
 */
public record Installed(List<Well> wells) {

    public Installed {
        wells = List.copyOf(wells);
    }

    private BankInScene bank(final Well well) {
        try {
            return new BankInScene(new Deriving(well.bank()).lifts());
        } catch (final IllegalArgumentException refused) {
            throw new IllegalArgumentException(well.name() + ": " + refused.getMessage(), refused);
        }
    }

    /** Each bank, to be put on the building called {@code building}. */
    public List<Subject.Put> put(final String building) {
        return wells.stream().map(well -> new Subject.Put(well.name(), bank(well), new Path(building),
                new Frame(new Spot(well.across(), 0, well.along()), well.turned()))).toList();
    }

    /** What moves each, by its name. */
    public Map<String, Mover> motions() {
        final Map<String, Mover> motions = new TreeMap<>();
        wells.forEach(well -> motions.put(well.name(), bank(well).mover()));
        return motions;
    }

    /** What each is drawn as, as it is lined. */
    public Map<Path, List<Worn>> worn() {
        return worn(new Surfaced());
    }

    /** The same, in the surfaces of a place that has {@code surfaces}, and perhaps other lifts in them. */
    public Map<Path, List<Worn>> worn(final Surfaced surfaces) {
        final Map<Path, List<Worn>> worn = new HashMap<>();
        // lifts that are the same are drawn as the very same meshes
        final Map<Lined, List<Clad.Piece>> clad = new HashMap<>();
        for (final Well well : wells) {
            final List<Deriving.Placed> lifts = new Deriving(well.bank()).lifts();
            for (int at = 0; at < lifts.size(); at++) {
                final Path lift = new Path(well.name(), "lift " + (at + 1));
                for (final Clad.Piece piece : clad.computeIfAbsent(new Lined(lifts.get(at).lift(), well.wall()),
                        lined -> new Clad(lined.facings()).pieces())) {
                    final List<String> parts = new ArrayList<>(lift.parts());
                    parts.addAll(piece.with());
                    worn.computeIfAbsent(new Path(lift.thing(), parts), any -> new ArrayList<>()).add(new Worn(
                            surfaces.of(piece.of()), piece.tint(), piece.mesh()));
                }
            }
        }
        return worn;
    }
}
