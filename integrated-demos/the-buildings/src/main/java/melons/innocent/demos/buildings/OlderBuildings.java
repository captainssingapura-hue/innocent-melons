package melons.innocent.demos.buildings;

import com.example.fxsuite.avatar.build.Apartments;
import com.example.fxsuite.avatar.build.Building;
import com.example.fxsuite.avatar.build.Church;
import com.example.fxsuite.avatar.build.EarthHouse;
import com.example.fxsuite.avatar.build.Pavilion;
import com.example.fxsuite.avatar.build.Pavilions;
import com.example.fxsuite.avatar.build.SkyHull;
import com.example.fxsuite.avatar.build.SkyPark;
import com.example.fxsuite.avatar.build.Temple;
import com.example.fxsuite.avatar.build.TowerBuildings;
import com.example.fxsuite.avatar.build.Towers;
import com.example.fxsuite.avatar.build.WallTower;
import com.example.fxsuite.campus.hq.LabHut;
import com.example.fxsuite.campus.hq.LuxuryHut;
import com.example.fxsuite.campus.hq.MainOffice;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.building.bench.Offered;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * The buildings of the first engine's own bench, and the campus's huts, each dressed as it was made to be: with its own
 * sizes to set, where it has them, and otherwise as it is. A hut's door is made one that opens, and the middle doors of
 * the temple hall are left out, so that it is gone into.
 */
record OlderBuildings() {

    List<Offered> offered() {
        final List<Offered> offered = new ArrayList<>(List.of(
                new Offered(new Older<>(new Buildings.Church(), (Set.OfChurch set) -> dressed(
                        Church.of(set.size()).building())), new Set.OfChurch(Church.Size.STANDARD), "Town church"),
                new Offered(new Older<>(new Buildings.Temple(), (Set.OfTemple set) -> dressed(
                        Temple.of(set.size()).building()).without("doors, bay " + set.size().bays() / 2 + ",")),
                        new Set.OfTemple(Temple.Size.STANDARD), "Temple hall"),
                new Offered(new Older<>(new Buildings.House(), (Set.OfEarthHouse set) -> dressed(
                        EarthHouse.of(set.size()).building()).doored()),
                        new Set.OfEarthHouse(EarthHouse.Size.STANDARD), "Earth house"),
                hut(MainOffice.name(), MainOffice.HUT)));
        LabHut.ALL.forEach(lab -> offered.add(hut(lab.name(), lab.hut())));
        for (final Pavilion.Spec pavilion : Pavilions.PRESETS) {
            offered.add(new Offered(new Older<>(new Buildings.Pavilion(), (Set.OfPavilion set) -> dressed(
                    Pavilion.of(set.pavilion()).building())), new Set.OfPavilion(pavilion), spoken(pavilion.name())));
        }
        offered.add(made(new Buildings.HomesTower(), "Brutalist apartments", () -> dressed(Apartments.building())));
        Towers.all().forEach(tower -> offered.add(made(new Buildings.MixedTower(), spoken(tower.name()),
                () -> dressed(TowerBuildings.of(tower)))));
        offered.add(new Offered(new Older<>(new Buildings.HotelTower(), (Set.OfWallTower set) -> dressed(
                WallTower.of(set.size()).building())), new Set.OfWallTower(WallTower.Size.STANDARD), "Wall tower"));
        offered.add(made(new Buildings.HotelTower(), "Sky park", this::park));
        return offered;
    }

    /** {@code thing}, as it was made, with nothing to set. */
    <T extends Leaf<?>> Offered made(final T thing, final String name, final Supplier<Solids> solids) {
        return new Offered(new Older<>(thing, (Set.AsMade<T> set) -> solids.get()), new Set.AsMade<T>(), name);
    }

    private Offered hut(final String name, final LuxuryHut hut) {
        return made(new Buildings.House(), name + ", a hut", () -> new Solids(hut.solids()).doored());
    }

    /** The park on the hull that lies across the wall towers, by itself on the ground. */
    private Solids park() {
        final SkyPark park = new SkyPark(SkyHull.standard());
        return dressed(SkyHull.standard().opened(park.holes()).building(SkyPark.NAME, Stream.concat(
                park.solids().stream(), Stream.of(park.waterSolid())).toList()));
    }

    private Solids dressed(final Building building) {
        return new Solids(building.dressed(building.own(), building.palettes().getFirst()));
    }

    private String spoken(final String name) {
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
