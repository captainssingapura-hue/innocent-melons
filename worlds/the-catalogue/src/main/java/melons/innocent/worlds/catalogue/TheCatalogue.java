package melons.innocent.worlds.catalogue;

import melons.innocent.vehicles.mocks.PanelsCatalogued;
import com.example.fxsuite.catalogue.Catalogue;
import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gaps;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.existence.Figures;
import com.example.fxsuite.existence.Made;
import com.example.fxsuite.existence.Plants;
import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.vulkan.bench.subject.BotsCatalogued;
import com.example.fxsuite.vulkan.onfoot.HoundCatalogued;
import com.example.fxsuite.vulkan.onfoot.UsualFigures;
import melons.innocent.building.mocks.HousesMocked;
import melons.innocent.building.scenes.BuildingsGoneAbout;
import melons.innocent.demos.roads.ride.RidesCatalogued;
import melons.innocent.figures.posed.FiguresCatalogued;
import melons.innocent.frame.driveline.PickupsCatalogued;
import melons.innocent.frame.truck.TrucksCatalogued;
import melons.innocent.plants.mocks.PlantsCatalogued;
import melons.innocent.houses.walk.HousesCatalogued;
import melons.innocent.plants.walk.TreesCatalogued;
import melons.innocent.shophouses.walk.ShopHousesCatalogued;
import melons.innocent.towers.walk.TowersCatalogued;
import melons.innocent.vehiclelab.motorcycle.BoxerCatalogued;
import melons.innocent.vehicles.boat.BoatCatalogued;
import melons.innocent.vehicles.mocks.UsualVehicles;
import melons.innocent.vehicles.osprey.OspreyCatalogued;

import java.util.List;
import java.util.stream.Stream;

/**
 * Every building, vehicle, plant and figure there is, as each owner says its own. An owner more is a line more here; a
 * thing more of an owner's needs nothing. Run, it lists them all with what each gives, and the kinds there is nothing
 * of.
 */
public record TheCatalogue() {

    /** All of it. */
    public Catalogue catalogue() {
        return new Catalogue(Stream.of(
                new BuildingsGoneAbout().entries(), new HousesCatalogued().entries(), new HousesMocked().entries(),
                new ShopHousesCatalogued().entries(), new TowersCatalogued().entries(),
                new RidesCatalogued().entries(), new PickupsCatalogued().entries(), new TrucksCatalogued().entries(),
                new BoxerCatalogued().entries(), new UsualVehicles().designs(), new PanelsCatalogued().entries(), new
                        BoatCatalogued().entries(), new OspreyCatalogued().entries(),
                new TreesCatalogued().entries(), new PlantsCatalogued().entries(),
                new FiguresCatalogued().entries(), new BotsCatalogued().entries(), new HoundCatalogued().entries())
                .<Entry>flatMap(List::stream).toList(), Stream.of(new HousesMocked().usual(),
                        new UsualVehicles().entries(), new UsualFigures().entries(), new PlantsCatalogued().usual())
                .flatMap(List::stream).toList());
    }

    /** What is given and what is missing, of every kind of building, vehicle, plant and figure. */
    public Gaps gaps() {
        return new Gaps(catalogue(), List.of(new Gaps.From(Made.TREE, new Buildings.Building()),
                new Gaps.From(Vehicles.TREE, new Vehicles.Vehicle()), new Gaps.From(Plants.TREE, new Plants.Plant()),
                new Gaps.From(Figures.TREE, new Figures.Figure())));
    }

    public static void main(final String[] args) {
        new TheCatalogue().gaps().lines().forEach(System.out::println);
    }
}
