package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.sky.Site;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A flight's readout says where on the Earth it is, and a spot so far from a site is where the Earth's size puts
 * it.
 */
class ReadoutTest {

    @Test
    void theReadoutSaysLatitudeAndLongitudeNorthOrSouthAndEastOrWestOrThatItIsNowhereOnEarth() {
        final Aloft still = new Aloft(new Vec3(0, 0, 0), 0, 4);
        final List<String> north = new Readout(still, 0, true, 0, 0, Optional.of(new double[] {27.98812, 86.92504}))
                .lines();
        assertTrue(north.contains("27.9881 N  86.9250 E"), north.toString());
        final List<String> south = new Readout(still, 0, true, 0, 0, Optional.of(new double[] {-33.8568, -70.6483}))
                .lines();
        assertTrue(south.contains("33.8568 S  70.6483 W"), south.toString());
        assertTrue(new Readout(still, 0, true, 0, 0, Optional.empty()).lines().contains("NOWHERE ON EARTH"));
    }

    @Test
    void aKilometreNorthIsNineThousandthsOfADegreeAndAKilometreEastMoreTheFurtherFromTheEquator() {
        final double[] atTheEquator = new Site(0, 100).offset(1_000, 1_000);
        assertEquals(0.00899, atTheEquator[0], 0.00002);
        assertEquals(100.00899, atTheEquator[1], 0.00002);
        final double[] atSixty = new Site(60, 10).offset(0, 1_000);
        assertEquals(60, atSixty[0], 1e-9);
        assertEquals(10 + 2 * 0.00899, atSixty[1], 0.0001);
    }
}
