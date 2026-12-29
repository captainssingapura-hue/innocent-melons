package melons.innocent.grounds.villages;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.building.mocks.Housing;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Underfoot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Houses put on a made-up hillside by where it says houses are: which of them stand, how, and what they are. */
class HomesTest {

    /** A hillside that rises so much for a way along, with a house said every so far each way and a tree beside it. */
    private record Hillside(double rise, double apart) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 20_000 + rise * along;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }

        @Override
        public List<Housed> houses(final DoubleBinaryOperator high) {
            final List<Housed> all = new ArrayList<>();
            for (int column = -4; column <= 4; column++) {
                for (int row = -4; row <= 4; row++) {
                    final double x = column * apart;
                    final double z = row * apart;
                    all.add(new Housed(new Spot(x, high.applyAsDouble(x, z), z), (column + row) * 7, 1, Housing
                            .values()[Math.floorMod(column * 3 + row, Housing.values().length)]));
                }
            }
            return all;
        }

        @Override
        public List<Housed> houses(final double across, final double along, final double reach,
                                   final DoubleBinaryOperator high) {
            return houses(high).stream().filter(one -> Math.abs(one.foot().across() - across) <= reach && Math.abs(one
                    .foot().along() - along) <= reach).toList();
        }

        @Override
        public boolean grows() {
            return true;
        }

        @Override
        public List<Grown> grown(final DoubleBinaryOperator high) {
            final List<Grown> all = new ArrayList<>();
            for (double x = -10_000; x <= 10_000; x += 500) {
                all.add(new Grown(new Spot(x, high.applyAsDouble(x, 0), 0), new Spot(0, 1, 0), 0, 1,
                        Growing.BROADLEAF));
            }
            return all;
        }

        @Override
        public Optional<Woods> woods() {
            return Optional.of(new Row(this));
        }
    }

    /** A hillside's trees as a wood fifteen metres high wherever they are asked about. */
    private record Row(Hillside side) implements Woods {

        @Override
        public double over(final double across, final double along) {
            return 1_500;
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            return side.grown(high).stream().filter(one -> Math.abs(one.foot().across() - across) <= reach && Math.abs(
                    one.foot().along() - along) <= reach).toList();
        }

        @Override
        public List<Grown> low(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
            return standing(across, along, reach, high).stream().map(one -> new Grown(one.foot(), one.up(), 0, 1,
                    Growing.GRASS)).toList();
        }
    }

    private Relief land(final double rise, final double apart) {
        return new Relief(new Hillside(rise, apart), 100_000, 100_000, 100_000, 3_125);
    }

    @Test
    void housesFarApartAllStandTheirFloorsOverTheHighestLandUnderThem() {
        final Relief land = land(0.05, 4_000);
        final Homes homes = new Homes(land, new HouseKinds(), List.of());
        assertEquals(81, homes.all().size());
        for (final Home home : homes.all()) {
            final double top = home.stands().at().up() - Plinth.UNDER;
            home.plinth().spots(50).forEach(spot -> assertTrue(land.high(spot.across(), spot.along()) < top, home
                    .name()));
            home.ground().spots(50).forEach(spot -> assertTrue(top - land.high(spot.across(), spot.along())
                    <= Plinth.FALLS + 5, "nor is any over the foot of its plinth"));
            assertTrue(home.stands().turned().turned(new Spot(0, 0, 1)).along() <= 1e-9, "each fronts south");
        }
    }

    @Test
    void noneStandsWhereTheLandIsTooSteepNorOnGroundThatIsKept() {
        assertEquals(List.of(), new Homes(land(0.4, 4_000), new HouseKinds(), List.of()).all());
        final Oblong kept = new Oblong(0, 0, 3_000, 3_000);
        final Homes homes = new Homes(land(0, 4_000), new HouseKinds(), List.of(kept));
        assertTrue(homes.all().size() < 81 && homes.all().size() > 70, "all but those on it: " + homes.all().size());
        assertTrue(homes.all().stream().noneMatch(home -> home.ground().meets(kept, Homes.LANE)));
    }

    @Test
    void ofHousesSaidTooNearEachOtherSomeStandAndNoTwoInEachOthersWay() {
        final List<Home> all = new Homes(land(0, 1_000), new HouseKinds(), List.of()).all();
        assertTrue(all.size() > 15 && all.size() < 60, "of 81 there are " + all.size());
        for (final Home one : all) {
            all.stream().filter(other -> other != one).forEach(other -> assertTrue(!one.ground().meets(other.ground(),
                    Homes.LANE), one.name() + " and " + other.name()));
        }
    }

    @Test
    void aHouseIsFoundByItsNameAloneAndHoldsToTheLawsOfAnyUmbrellaObject() {
        final Relief land = land(0.05, 4_000);
        final Village village = new Village(land, List.of());
        final Scene scene = village.into(new Scene().changes()).scene();
        for (int kind = 0; kind < village.homes().kinds().count(); kind++) {
            assertEquals(List.of(), new Laws(village.homes().kinds().thing(kind), 10).problems(), village.homes()
                    .kinds().said(kind));
        }
        final Home home = village.homes().all().get(40);
        assertEquals(home.stands().at(), scene.frame(new Path(Village.NAME, home.name())).at());
        assertEquals(new Path(Village.NAME, home.name(), "house", "room 1 of storey 1"), scene.space(home.stands()
                .outward(new Spot(0, 100, 0))).orElseThrow());
        final Underfoot on = new Underfoot(scene);
        final double walk = village.homes().kinds().plinth(home.kind()).deep() + Plinth.WALK / 2;
        assertEquals(Optional.of(new Materials.Rubble()), on.at(home.stands().outward(new Spot(0, -Plinth.UNDER, walk)))
                .orElseThrow().of(), "the walk round it");
        assertTrue(on.at(home.stands().outward(new Spot(0, 0, 0))).orElseThrow().of().isPresent(), "its floor");
        assertEquals(new Stacked(land).umbrella().bounds().most().up() + 2_000, scene.thing(Village.NAME).umbrella()
                .bounds().most().up(), 1e-6);
    }

    @Test
    void nothingGrowsWhereAHouseIsAndTheRestIsAsItWas() {
        final Relief land = land(0, 4_000);
        final Village village = new Village(land, List.of());
        final Heights before = land.heights().orElseThrow();
        final Heights after = village.cleared(before);
        final HashSet<Grown> gone = new HashSet<>(before.grown(land::high));
        gone.removeAll(after.grown(land::high));
        assertTrue(!gone.isEmpty() && gone.size() < before.grown(land::high).size());
        gone.forEach(one -> assertTrue(village.homes().all().stream().anyMatch(home -> home.ground().off(one.foot())
                < 250)));
        assertEquals(List.of(), after.houses(land::high), "no stand-in is left");
        assertEquals(before.high(300, 700), after.high(300, 700));
    }

    @Test
    void norDoesItsWoodReachOverAHouse() {
        final Relief land = land(0, 4_000);
        final Village village = new Village(land, List.of());
        final Heights after = village.cleared(land.heights().orElseThrow());
        final Woods woods = after.woods().orElseThrow();
        assertEquals(new HashSet<>(after.grown(land::high)), new HashSet<>(woods.standing(0, 0, 10_000, land::high)));
        final Spot home = village.homes().all().getFirst().stands().at();
        assertEquals(0, woods.over(home.across(), home.along()), "nothing over a house");
        assertEquals(1_500, woods.over(home.across() + 2_000, home.along() + 2_000), "between them it is as it was");
        final List<Grown> low = woods.low(0, 0, 10_000, land::high);
        assertTrue(!low.isEmpty() && low.stream().allMatch(one -> village.homes().all().stream().noneMatch(house -> house
                .ground().off(one.foot()) < 1e-6)), "nor does grass lie in a house");
        assertTrue(low.size() < land.heights().orElseThrow().woods().orElseThrow().low(0, 0, 10_000, land::high).size());
    }
}
