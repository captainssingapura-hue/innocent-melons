package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Material;
import com.example.fxsuite.avatar.build.Solid;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.forms.Tint;

import java.util.List;
import java.util.Optional;

/**
 * What colours the towers of a town wear. A tower is built in bare metal and clear glass, and a hundred of them would
 * be all alike. Here each is given its cladding's colour and its glass's, by its number, out of a few, so that however
 * many towers there are they are drawn in as few colours. Whatever else a building is of stays as it is.
 */
record Liveries() {

    private static final int APART = 3;

    private List<Optional<Tint>> claddings() {
        return List.of(Optional.empty(), Optional.of(new Tint("#b9ab8f")), Optional.of(new Tint("#4c6478")),
                Optional.of(new Tint("#d9dbd8")), Optional.of(new Tint("#7a5f46")), Optional.of(new Tint("#2f353c")),
                Optional.of(new Tint("#5d7266")), Optional.of(new Tint("#96604a")));
    }

    private List<Optional<Tint>> glasses() {
        return List.of(Optional.of(new Tint("#5f86a3")), Optional.empty(), Optional.of(new Tint("#6d9a8d")),
                Optional.of(new Tint("#8f7d60")), Optional.of(new Tint("#56616c")));
    }

    /** {@code design}, the {@code number}th of its town, in its colours, if it is a tower. */
    Design worn(final Design design, final int number) {
        if (!tower(design)) {
            return design;
        }
        final Optional<Tint> cladding = claddings().get(number * APART % claddings().size());
        final Optional<Tint> glass = glasses().get(number % glasses().size());
        final Structure is = design.structure();
        return new Design(design.name(), design.thing(), new Structure(is.parts().stream().map(part ->
                new Structure.Part(part.element(), worn(part.solid(), cladding, glass))).toList(), is.shape(),
                is.rooms(), is.waysIn(), is.stairs(), is.wells()));
    }

    private boolean tower(final Design design) {
        return design.thing().lineage().contains(new Buildings.IconicTower())
                || List.of(new Buildings.OfficeTower(), new Buildings.HotelTower(), new Buildings.MixedTower(),
                new Buildings.HomesTower()).contains(design.thing());
    }

    private Solid worn(final Solid solid, final Optional<Tint> cladding, final Optional<Tint> glass) {
        if (solid.tint().isPresent()) {
            return solid;
        }
        return switch (solid.material()) {
            case METAL -> cladding.map(solid::tinted).orElse(solid);
            case GLASS -> glass.map(solid::tinted).orElse(solid);
            default -> solid;
        };
    }
}
