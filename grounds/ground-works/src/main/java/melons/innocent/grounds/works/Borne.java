package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.grounds.core.Relief;
import melons.innocent.towers.core.Bearings;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a building is borne by a groundwork, proved from the two sides by geometry alone: every place the building
 * bears lies on a pier that comes up to its foot, every pier goes down to the solid layer under itself, and every
 * pier is within the block.
 */
public record Borne(Bearings bears, Anchors anchors, Relief land, Site site) {

    private static final double NEAR = 0.01;

    /** What is wrong, in words; nothing where the building is borne. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        for (final Bounds foot : bears.feet()) {
            if (anchors.piers().stream().noneMatch(pier -> pier.most().up() >= foot.least().up() - NEAR
                    && pier.least().across() <= foot.least().across() + NEAR
                    && pier.most().across() >= foot.most().across() - NEAR
                    && pier.least().along() <= foot.least().along() + NEAR
                    && pier.most().along() >= foot.most().along() - NEAR)) {
                problems.add("nothing is under where the building bears at " + foot);
            }
        }
        for (final Bounds pier : anchors.piers()) {
            if (pier.least().up() > new Reaching(land, site).down(pier.least(), pier.most(), 0) + NEAR) {
                problems.add("the pier " + pier + " stops short of the solid layer");
            }
            if (pier.least().up() < anchors.block().least().up() - NEAR) {
                problems.add("the pier " + pier + " goes below its block");
            }
        }
        return problems;
    }
}
