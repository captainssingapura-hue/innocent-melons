package melons.innocent.vehicles.mocks;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * A mock of a vehicle, made from its sheet and nothing else, as its kind looks: every wheel, body, cab and load is
 * where the sheet has it, in a few dozen plain pieces, each sort of them in a colour of its own. So whatever an engine
 * goes by is what is seen, and one can be driven, run into or stood far off before there is a model.
 *
 * @param kind  which kind of vehicle it is
 * @param sheet the sheet it is made from
 * @param engine the engine in it, for where that is seen; nothing, where it has none
 */
public record Mock(Leaf<?> kind, Sheet sheet, Optional<InIt> engine) {

    private static final double CM = 100;

    /** One with the engine usual in its kind. */
    public Mock(final Leaf<?> kind, final Sheet sheet) {
        this(kind, sheet, new Engines().of(kind));
    }

    /** All it is made of. */
    public List<Shape> shapes() {
        final Shapes shapes = new Shapes();
        new Look.Looks().of(this).drawn(sheet, shapes);
        return shapes.all();
    }

    /** What of it is run into: the sheet's boxes, and one round each of its wheels or its tracks. */
    public Umbrella solid() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        sheet.blocks().forEach(block -> parts.put(block.name(), fitted(block.bounds())));
        if (sheet.carried() instanceof Carried.OnWheels on) {
            for (int axle = 0; axle < on.axles().size(); axle++) {
                final Axle its = on.axles().get(axle);
                for (int wheel = 0; wheel < its.across().size(); wheel++) {
                    parts.put("wheel " + (wheel + 1) + " of axle " + (axle + 1), fitted(round(its, its.across()
                            .get(wheel))));
                }
            }
        } else if (sheet.carried() instanceof Carried.OnTracks on) {
            parts.put("left track", fitted(track(on, -1)));
            parts.put("right track", fitted(track(on, 1)));
        }
        return new Made(parts);
    }

    private Umbrella.Fitted fitted(final Bounds box) {
        return new Umbrella.Fitted(new Frame(), new Plain(box));
    }

    /** The box round a tyre of {@code axle} that is {@code across}. */
    private Bounds round(final Axle axle, final double across) {
        final double radius = axle.tyre().radius();
        final double half = axle.tyre().width() / 2;
        return new Bounds(new Spot(across - half, 0, -axle.behind() - radius).times(CM),
                new Spot(across + half, 2 * radius, radius - axle.behind()).times(CM));
    }

    /** The box round a track: what of it lies on the ground, and the turn round the wheel at either end. */
    private Bounds track(final Carried.OnTracks on, final int side) {
        final double middle = side * on.track() / 2;
        final double end = on.along() / 2 + on.high() / 2;
        return new Bounds(new Spot(middle - on.wide() / 2, 0, -on.middle() - end).times(CM),
                new Spot(middle + on.wide() / 2, on.high(), end - on.middle()).times(CM));
    }
}
