package melons.innocent.earth.climates;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.heights.EarthHeights;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.regions.text.Kept;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Studies;
import melons.innocent.earth.studies.Study;
import melons.innocent.core.attributes.Source;
import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Location;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * The climates the globe has, region by region. Only the studies that reach a location are looked in for it.
 *
 * @param studies what is studied of the Earth
 * @param relief  how high the Earth is; where that is not known, no region is found and there is no climate
 * @param found   what finds a study's regions on an Earth so high
 */
public record GlobeClimates(List<Study> studies, Relief relief, BiFunction<Study, Relief, OnLand> found) {

    public GlobeClimates {
        studies = List.copyOf(studies);
    }

    /** Those of every study there is, their regions and the Earth's heights as they are kept on this computer. */
    public GlobeClimates() {
        this(new Studies().all(), new EarthHeights().relief(), new Kept()::of);
    }

    /** That at a location; nothing, where it is in no region. */
    public Optional<Climate> at(final Location location) {
        final Spot spot = new Spot(location.north(), location.east());
        return relief.known() ? studies.stream().filter(study -> study.middle().km(spot) <= study.wide()).map(study ->
                found.apply(study, relief)).flatMap(land -> land.at(spot).map(region -> climate(land, region, spot))
                .stream()).findFirst() : Optional.empty();
    }

    private Climate climate(final OnLand land, final Region region, final Spot spot) {
        return new RegionClimate(region.climate(), new Measured(land, relief).of(region)).at(spot
                .north());
    }

    /** A place whose climate is this globe's, unless one is said of it. */
    public Here here() {
        return new Here(new Source.Derived(new ByGlobe(new Here().location(), this)));
    }
}
