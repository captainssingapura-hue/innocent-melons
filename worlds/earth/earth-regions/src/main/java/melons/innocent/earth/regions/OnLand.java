package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.globe.Tint;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.Optional;

/** A study as the land has it: its borders where the rivers and the mountains are, and its regions filled between. */
public final class OnLand implements Tint {

    private static final int OPAQUE = 0xff000000;

    private final Study study;
    private final Cells cells;
    private final List<String> gaps;

    /** {@code drawn} on an Earth as high as {@code relief}, which is to be known. This takes a second or so. */
    public OnLand(final Study drawn, final Relief relief) {
        if (!relief.known()) {
            throw new IllegalArgumentException("nothing can be followed on an Earth not measured");
        }
        final Ground ground = new Ground(drawn, relief);
        this.study = new Fitted(ground).of(drawn);
        final Filled filled = new Filled(ground, study);
        this.cells = filled.cells();
        this.gaps = List.copyOf(filled.gaps());
    }

    /** One found before, with nothing wrong with it: {@code study} brought to the land, and whose each cell is. */
    public OnLand(final Study study, final Cells cells) {
        this.study = study;
        this.cells = cells;
        this.gaps = List.of();
    }

    /** The study with its borders brought to the land. */
    public Study study() {
        return study;
    }

    /** The region a spot is in, where it is in one. */
    public Optional<Region> at(final Spot spot) {
        final int number = cells.number(spot);
        return number < 0 ? Optional.empty() : Optional.of(study.regions().get(number));
    }

    /** What is wrong with its borders, in words: regions that run together, or out of the study. */
    public List<String> gaps() {
        return gaps;
    }

    /** Whose each cell of the land round it is. */
    public Cells cells() {
        return cells;
    }

    /** The colour of the region there. */
    @Override
    public int colour(final double north, final double east) {
        return at(new Spot(north, east)).map(region -> OPAQUE | region.colour()).orElse(0);
    }
}
