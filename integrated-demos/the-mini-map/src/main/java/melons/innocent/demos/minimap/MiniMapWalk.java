package melons.innocent.demos.minimap;

import melons.innocent.demos.roads.ride.InTheVillage;

import java.io.IOException;

/**
 * The mini map gone about: a figure on foot in the village street, a motorcycle and two cars on the road beside it,
 * each taken and left with T ({@link InTheVillage}). {@code -Dride.at=} and {@code -Dride.saloon=} say how far along
 * the road the motorcycle stands, the figure beside it, and the saloon is parked, in metres. With
 * {@code -Dride.machine=none} it is walked and flown over as any map is, with no machine on it; and so it is where
 * {@code -Dbench.at=} says somewhere else to begin.
 */
public final class MiniMapWalk {

    /**
     * How far along the road, in metres, the machines stand between the shops: the motorcycle, the large car behind it,
     * and the saloon over the road, facing the other way. Nothing stops one machine going through another, so none is
     * parked before another.
     */
    private static final double MOTORCYCLE = 702;
    private static final double SUV = 690;
    private static final double SALOON = 3_172;

    private MiniMapWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final MiniMap.Whole map = new MiniMap().whole();
        if ("none".equals(System.getProperty("ride.machine")) || System.getProperty("bench.at") != null) {
            map.walk().walked();
            return;
        }
        final MiniMapWalk asked = new MiniMapWalk();
        new InTheVillage(map.walk().opened(), map.road(), asked.said("ride.at", MOTORCYCLE), SUV, asked.said(
                "ride.saloon", SALOON)).run();
    }

    private double said(final String name, final double otherwise) {
        return Double.parseDouble(System.getProperty(name, String.valueOf(otherwise)));
    }
}
