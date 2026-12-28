package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Figures;
import melons.innocent.core.moves.Long;

import java.util.List;

/** The robot dog, for the catalogue. */
public record HoundCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new Entry("robot dog", new Named<>(new Figures.FourLegged(), "Robot dog"), "A low trunk on four"
                + " legs, and four arms along its flanks that stand out to fly it.").giving(Gives.SHEET, Long.class,
                        () -> new Long(1)).giving(Gives.PARTS, Hound.class, () -> new Hound(1))
                .giving(Gives.STATES, Hound.class, () -> new Hound(1)));
    }
}
