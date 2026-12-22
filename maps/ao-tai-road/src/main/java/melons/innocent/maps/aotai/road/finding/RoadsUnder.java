package melons.innocent.maps.aotai.road.finding;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.works.under.Taken;
import melons.innocent.road.sections.MapWorks;

/**
 * What the groundwork of a section is to keep off: another road under where a pier of it would stand, or its earth
 * lie, or beside that nearer than its barriers need. A pier ends under the road it carries, and a road over that is not
 * in its way; nor is the section itself, which its own earth may lie against where it winds. Over the sea, in
 * centimetres.
 *
 * @param roads every road there is
 * @param own   the section whose groundwork it is
 */
record RoadsUnder(MapWorks roads, String own) implements Taken {

    /** How far beside a spot is looked at, and how much lower than it a road is to be under it, in centimetres. */
    private static final double BESIDE = 150;
    private static final double UNDER = 100;

    @Override
    public boolean at(final Spot spot) {
        for (double across = -BESIDE; across <= BESIDE; across += BESIDE) {
            for (double along = -BESIDE; along <= BESIDE; along += BESIDE) {
                if (under(spot, spot.across() + across, spot.along() + along)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean under(final Spot spot, final double across, final double along) {
        return roads.works().entrySet().stream().filter(one -> !one.getKey().equals(own)).flatMap(one -> one.getValue()
                .heights(across, along).stream()).anyMatch(up -> up < spot.up() - UNDER);
    }
}
