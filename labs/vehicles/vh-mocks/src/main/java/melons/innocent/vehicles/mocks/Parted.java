package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A mock as whatever is put together of parts is handed over, so that what draws and turns a vehicle made of parts
 * draws and turns it: each shape a part of its own, called what it is there, coated and not bare.
 */
public final class Parted {

    private final Map<PartAt, Shape> of = new LinkedHashMap<>();
    private final Assembled built;

    /** {@code mock} as such. */
    public Parted(final Mock mock) {
        this(mock.shapes());
    }

    /** All those as such. */
    public Parted(final List<Shape> shapes) {
        final Map<PartAt, Vec3> placed = new LinkedHashMap<>();
        for (final Shape shape : shapes) {
            final PartAt part = new PartAt(new Part(shape.name(), group(shape.sort()), false, List.of(), shape.mesh(),
                    new Made(shape.sort() == Shape.Sort.TYRE ? Material.RUBBER : Material.STEEL, false)), Side.MIDDLE);
            of.put(part, shape);
            placed.put(part, shape.at());
        }
        this.built = new Assembled(placed, List.of(), List.of());
    }

    /** It, put together. */
    public Assembled built() {
        return built;
    }

    /** Which shape of the mock each part is. */
    public Map<PartAt, Shape> shapes() {
        return Map.copyOf(of);
    }

    private Group group(final Shape.Sort sort) {
        return switch (sort) {
            case BODY, CABIN, LOAD, WING, DECK -> Group.BODYWORK;
            case METAL -> Group.TRIM;
            case SPRING -> Group.SPRINGS;
            case GLASS, SCREEN -> Group.GLASS;
            case LAMP -> Group.LAMPS;
            case TAIL -> Group.TAIL_LAMPS;
            case UNDER -> Group.UNDERBODY;
            case SEAT -> Group.SEATS;
            case RIDER, LIMB, JOINT -> Group.CREW;
            // over whoever looks out from there, as a glass roof is, and as little to be seen by them
            case HEAD, EYES -> Group.ROOF;
            case TYRE, TRACK -> Group.TYRES;
            case WHEEL -> Group.WHEELS;
            case ROTOR -> Group.DRIVELINE;
            case HITCH -> Group.COUPLING;
        };
    }
}
