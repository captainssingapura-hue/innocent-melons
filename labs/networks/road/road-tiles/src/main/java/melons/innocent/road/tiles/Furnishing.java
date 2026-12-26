package melons.innocent.road.tiles;

import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.common.CommonDefaults;
import melons.innocent.road.standard.defaults.Defaults;

import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

/**
 * What is said of the things along roads, by all who may say it: each kind by itself.
 *
 * @param barriers what stands along their edges
 * @param linings  what the walls of their tunnels are lined with, if with anything
 * @param paddings what the ground between two ways is laid with
 */
public record Furnishing(Defaults<BarrierType> barriers, Defaults<Optional<Lining>> linings,
                         Defaults<Padding> paddings) {

    /** Nothing said by anybody but the common standard. */
    public Furnishing() {
        this(new Defaults<>(new SectionValues<>(), new TreeMap<>(), List.of(), new CommonDefaults().linings()));
    }

    /** Nothing but that, and what is said of linings. */
    public Furnishing(final Defaults<Optional<Lining>> linings) {
        this(linings, new Defaults<>(new SectionValues<>(), new TreeMap<>(), List.of(),
                new CommonDefaults().paddings()));
    }

    /** Nothing but that, and what is said of linings and of paddings. */
    public Furnishing(final Defaults<Optional<Lining>> linings, final Defaults<Padding> paddings) {
        this(new Defaults<>(new SectionValues<>(), new TreeMap<>(), List.of(), new CommonDefaults().barriers()),
                linings, paddings);
    }
}
