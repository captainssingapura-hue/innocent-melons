package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.Valley;
import melons.innocent.grounds.works.Opened;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A piece's neighbours: where each lies, which are left out, and that each joins the next as the land itself does. */
class SiblingsTest {

    @Test
    void everyPieceOfTheUsualSizeHasAllItsNeighboursAndTheyLieRightAgainstEachOther() {
        for (final Cutting of : Cutting.values()) {
            final Siblings two = new Siblings(new Piece(of, 250, Set.of()), 2);
            assertEquals(25, new HashSet<>(two.all()).size(), of.said());
            assertEquals(0, two.missing());
            assertTrue(two.all().getFirst().middle());
            assertEquals(9, new Siblings(two.middle(), 1).all().size());
        }
        final Siblings ring = new Siblings(new Piece(Cutting.EDGE, 250, Set.of()), 1);
        assertEquals(new Vec3(25_000, 0, -25_000), ring.stands(new Siblings.At(1, -1)));
        assertTrue(ring.rim(new Siblings.At(1, 0), 1, 0));
        assertFalse(ring.rim(new Siblings.At(1, 0), 0, 1));
        assertFalse(ring.rim(new Siblings.At(0, 0), -1, 0));
    }

    @Test
    void whatTheLandDoesNotReachToIsLeftOutAndSaid() {
        final Siblings far = new Siblings(new Piece(Cutting.EDGE, 1_000, Set.of()), 2);
        assertTrue(far.missing() > 0);
        assertEquals(25, far.all().size() + far.missing());
    }

    @Test
    void eachJoinsTheNextAtTheVerySameHeightAllAlongTheirEdgeAndAllStandOnOneFoot() {
        final Place valley = new Valley().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
        final Map<Siblings.At, Opened> all = new Siblings(new Piece(Cutting.HILL, 250, Set.of()), 1).opened();
        final Relief middle = land(all, 0, 0);
        for (double along = -12_500; along <= 12_500; along += 625) {
            assertEquals(middle.made(12_500, along), land(all, 1, 0).made(-12_500, along), 1e-6);
            assertEquals(middle.made(along, -12_500), land(all, 0, -1).made(along, 12_500), 1e-6);
            assertEquals(land(all, -1, 1).made(12_500, along), land(all, 0, 1).made(-12_500, along), 1e-6);
        }
        assertEquals(1, all.values().stream().map(one -> one.composed().sited().relief().foot()).distinct().count());
        assertEquals(List.of(9), List.of(all.size()));
    }

    private Relief land(final Map<Siblings.At, Opened> all, final int across, final int along) {
        return all.get(new Siblings.At(across, along)).composed().sited().relief();
    }
}
