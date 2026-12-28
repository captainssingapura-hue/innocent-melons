package melons.innocent.figures.posed;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.catalogued.BodiesCatalogued;
import melons.innocent.core.posture.Biped;

import java.util.List;

/** The shop's bodies as figures that move, for the catalogue: how big each is to what walks it, and each posed. */
public record FiguresCatalogued() {

    /** Each of them, barefoot. */
    public List<Entry> entries() {
        return new BodiesCatalogued().entries().stream().map(entry -> entry.giving(Gives.SHEET, Biped.class,
                () -> built().sizes()).giving(Gives.STATES, Posing.class, () -> new Posing(built()))).toList();
    }

    private Built built() {
        return new Built(Proportions.MODEL, new Footwear());
    }
}
