package melons.innocent.demos.everest;

import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.lettings.Tenanted;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.walk.Stand;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The base camp's tower let roughly, by the contract every building is let by: a tourist centre across every division
 * of its two lowest storeys and a hotel across the six over them, each a space of its own to be in with nothing fitted
 * out but a board with its name, and the tower kept as it is in both, nothing of it left out. It is passed over where
 * the elevation cache has not the files.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampTowerLetTest {

    private Street street;

    @BeforeAll
    void sitedOnce() {
        Assumptions.assumeTrue(new Cached().has(), "the elevation cache has not the files");
        street = new Street();
    }

    @Test
    void aTouristCentreOnItsTwoLowestStoreysAndAHotelOverThemEachASpaceAndTheTowerKept() {
        final Tenanted centre = street.tenancy("the base camp's tourist centre");
        final Tenanted hotel = street.tenancy("the base camp's hotel");
        assertEquals(0, centre.letting().storey());
        assertEquals(2, centre.letting().storeys());
        assertEquals(2, hotel.letting().storey());
        assertEquals(6, hotel.letting().storeys());
        for (final Tenanted one : new Tenanted[] {centre, hotel}) {
            final Bounds room = one.room();
            // a little in from its front, at the height of a head over its lowest floor
            final Spot at = street.frame(one).outward(new Spot((room.least().across() + room.most().across()) / 2,
                    room.least().up() + 170, room.least().along() + 150));
            assertEquals(Optional.of(new Path(one.letting().address())), street.scene().space(at),
                    "in " + one.letting().address());
        }
        final Tenants tenants = street.sited().tenants().orElseThrow();
        for (final Tenanted one : new Tenanted[] {centre, hotel}) {
            final Faces faces = tenants.stand().faces(tenants.stand().matrix().stood().stream().filter(stood -> stood
                    .existence().equals(one.tenancy())).findFirst().orElseThrow());
            assertEquals(1, faces.panels().size(), "nothing fitted out but its board");
            assertEquals(1, faces.sheets().size(), "and its name on it");
        }
        final Sited.Plot tower = street.plot(street.built().camp().asked().building().id().address());
        final Stand stand = street.sited().stands().stream().filter(one -> one.matrix().stood().contains(tower.stood()))
                .findFirst().orElseThrow();
        final Sited bare = street.built().camp().sited();
        final Stand alone = bare.stands().getFirst();
        assertEquals(alone.faces(alone.matrix().stood().getFirst()).panels().size(), stand.faces(tower.stood())
                .panels().size(), "the tower's own faces, all of them");
        final double top = street.frame(centre).outward(new Spot(0, centre.room().most().up(), 0)).up();
        final double bottom = street.frame(hotel).outward(new Spot(0, hotel.room().least().up(), 0)).up();
        assertTrue(top < bottom + 1, "the hotel over the centre: " + top + ", " + bottom);
    }
}
