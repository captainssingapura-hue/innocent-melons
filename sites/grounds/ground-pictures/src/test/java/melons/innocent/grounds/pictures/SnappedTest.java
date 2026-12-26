package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A rough outline put on the edges of what it was drawn round. */
class SnappedTest {

    /** A building 40 m by 24 m, turned 20 degrees, a little paler than the ground it stands on. */
    private Seen block() {
        final double turn = Math.toRadians(20);
        return (east, north) -> {
            final double across = east * Math.cos(turn) + north * Math.sin(turn);
            final double along = -east * Math.sin(turn) + north * Math.cos(turn);
            final int grey = Math.abs(across) <= 20 && Math.abs(along) <= 12 ? 190 : 170;
            return grey << 16 | grey << 8 | grey;
        };
    }

    private double[] turned(final double across, final double along) {
        final double turn = Math.toRadians(20);
        return new double[] {across * Math.cos(turn) - along * Math.sin(turn), across * Math.sin(turn) + along
                * Math.cos(turn)};
    }

    @Test
    void anOutlineDrawnSomeMetresOffAndAskewComesToTheBuildingsOwnCorners() {
        final List<double[]> rough = List.of(turned(-22, -10), turned(19, -14), turned(22, 10), turned(-18, 14));
        final List<double[]> found = new Snapped(block()).of(rough);
        final List<double[]> truly = List.of(turned(-20, -12), turned(20, -12), turned(20, 12), turned(-20, 12));
        for (int at = 0; at < 4; at++) {
            assertEquals(truly.get(at)[0], found.get(at)[0], 1.5, "corner " + at + " east");
            assertEquals(truly.get(at)[1], found.get(at)[1], 1.5, "corner " + at + " north");
        }
    }
}
