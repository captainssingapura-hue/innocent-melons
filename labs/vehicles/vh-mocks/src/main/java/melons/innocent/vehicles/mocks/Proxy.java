package melons.innocent.vehicles.mocks;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Sheet;

import java.util.Optional;

/**
 * All that stands in for a vehicle not made yet and lets it be driven: its figures, the engine in it, and where whoever
 * drives it looks out from.
 *
 * @param kind   which kind of vehicle it is
 * @param sheet  its sheet, the weight of its engine in it
 * @param engine its engine with the gears behind it, and where that sits
 * @param eyes   its driver's eyes, in metres from the vehicle's nought
 */
public record Proxy(Leaf<?> kind, Sheet sheet, InIt engine, Spot eyes) {

    /** What is usual of {@code kind}; refused, of what no engine drives by its wheels. */
    public Proxy(final Leaf<?> kind) {
        this(kind, new Sheets().of(kind), new Engines().of(kind).orElseThrow(), new Seats().of(kind).orElseThrow());
    }

    /** Its mock. */
    public Mock mock() {
        return new Mock(kind, sheet, Optional.of(engine));
    }
}
