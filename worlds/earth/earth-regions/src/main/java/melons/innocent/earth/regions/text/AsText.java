package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Cells;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Place;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * A study and its regions as the land has them, written as text to be read by people and by {@link FromText}: first
 * what the study is, then region by region what is said of it and the way round it, cut by what is beside it, then the
 * borders as they are drawn, and the places. All of it is in the text: whoever reads it needs neither the heights nor
 * the study.
 *
 * @param land the study on the land, with nothing wrong with its borders
 * @param mark what its regions were found from
 */
public record AsText(OnLand land, String mark) {

    /** The text. */
    public String text() {
        final Study study = land.study();
        final List<String> names = study.regions().stream().map(Region::name).toList();
        if (!land.gaps().isEmpty() || names.stream().distinct().count() < names.size()) {
            throw new IllegalArgumentException("regions that run together or are called the same: " + study.name());
        }
        final Page page = new Page();
        head(page);
        final Boxes boxes = new Boxes(land.cells(), names.size());
        final Beside beside = new Beside(names);
        for (int region = 0; region < names.size(); region++) {
            page.gap();
            said(page, study.regions().get(region));
            new Shape(land.cells(), region + 1, boxes.of(region), beside).on(page);
        }
        study.borders().forEach(border -> border(page, border));
        places(page, study.places());
        page.gap();
        page.line("end", "of " + study.name());
        return page.text();
    }

    private void head(final Page page) {
        final Study study = land.study();
        final Cells cells = land.cells();
        final Degrees degrees = new Degrees();
        page.line("earth regions,", "form " + FromText.FORM);
        page.line("study", study.name());
        page.line("  said", study.said());
        page.line("  middle", spot(study.middle()));
        page.line("  wide", study.wide() + " km");
        study.read().forEach(read -> page.line("  read", read));
        page.line("mark", mark);
        page.line("cells", "from " + degrees.north(cells.north()) + ' ' + degrees.east(cells.west()) + ", " + cells
                .rows() + " down, " + cells.columns() + " across");
        page.line("regions", String.valueOf(study.regions().size()));
        page.line("borders", String.valueOf(study.borders().size()));
        page.line("places", String.valueOf(study.places().size()));
    }

    private void said(final Page page, final Region region) {
        final Climate climate = region.climate();
        page.line("region", region.name());
        page.line("  divided", region.after());
        page.line("  seeds", region.seeds().stream().map(this::spot).collect(Collectors.joining(" ")));
        page.line("  ground", region.ground());
        page.line("  climate", "January " + climate.north() + " in the north, " + climate.south()
                + " in the south, July " + climate.july() + ", rain " + climate.rain() + " mm");
        page.line("  ice", region.ice());
        page.line("  landforms", list(region.typical()));
        if (!region.inPlaces().isEmpty()) {
            page.line("  in places", list(region.inPlaces()));
        }
        page.line("  colour", String.format(Locale.ROOT, "%06x", region.colour()));
    }

    /** Several things in one line, with a mark between them that none of them has in it. */
    private String list(final List<String> things) {
        if (things.stream().anyMatch(thing -> thing.isEmpty() || thing.contains(FromText.AND))) {
            throw new IllegalArgumentException("these cannot be told apart in one line: " + things);
        }
        return String.join(FromText.AND, things);
    }

    private void border(final Page page, final Border border) {
        final Degrees degrees = new Degrees();
        page.gap();
        page.line("border", border.name());
        page.line("  follows", border.follows().said());
        page.line("  over", border.over() + " km");
        page.words("  ", border.line().stream().map(spot -> degrees.fineNorth(spot.north()) + ',' + degrees.fineEast(
                spot.east())));
    }

    private void places(final Page page, final List<Place> places) {
        IntStream.range(0, places.size()).forEach(one -> {
            final Place place = places.get(one);
            if (one == 0 || places.get(one - 1).kind() != place.kind()) {
                page.gap();
                page.line("places of", place.kind().said());
            }
            page.line("  " + spot(place.spot()), place.name());
        });
    }

    private String spot(final Spot spot) {
        return spot.north() + "," + spot.east();
    }
}
