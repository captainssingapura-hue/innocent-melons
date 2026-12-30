package melons.innocent.vehicles.mocks;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Sheet;

import java.util.List;
import java.util.Optional;

/**
 * All that stands in for a vehicle not made yet and lets it be driven: its figures, the engine in it, and where whoever
 * drives it looks out from.
 *
 * @param kind   which kind of vehicle it is
 * @param sheet  its sheet, the weight of its engine in it
 * @param engine its engine with the gears behind it, and where that sits; nothing, where its sheet says all there is to
 *               what turns its rotors
 * @param eyes   its driver's eyes, in metres from the vehicle's nought
 */
public record Proxy(Leaf<?> kind, Sheet sheet, Optional<InIt> engine, Spot eyes) {

    /** One with that engine. */
    public Proxy(final Leaf<?> kind, final Sheet sheet, final InIt engine, final Spot eyes) {
        this(kind, sheet, Optional.of(engine), eyes);
    }

    /** What is usual of {@code kind}; refused, of what nobody sits in to drive or fly it. */
    public Proxy(final Leaf<?> kind) {
        this(kind, new Sheets().of(kind), new Engines().of(kind), new Seats().of(kind).orElseThrow());
    }

    /** What of it is let down or up, about a hinge, the same way about as its mock has it. */
    public List<Gate> gates() {
        return new Holds.Of(sheet).gates();
    }

    /** Its mock. */
    public Mock mock() {
        return new Mock(kind, sheet, engine);
    }
}
