package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.Sprocket;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.Crankshaft;
import melons.innocent.powertrain.parts.CrankshaftFigures;
import melons.innocent.powertrain.parts.OnCrank;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What an engine's crankshaft is made to ({@link Crankshaft}), at rest in its block: forged from titanium, a pushrod
 * engine's from steel, bare; a main journal in each bulkhead; a pin for each throw, half the stroke out, where its
 * rods' big ends turn, one rod's wide in line, two rods' wide where a V's banks share it, two pins side by side where a
 * V6's are split, a pin to each cylinder between two journals in a boxer; webs from each throw's ends to the journals
 * beside it, each with its counterweight swung opposite the pin; the nose at the front, a sprocket on it for each
 * bank's timing chain ({@link ChainFigures}), the flange at the rear for the flywheel. Its points: each main journal,
 * each cylinder's pin under its rod, and each sprocket's middle.
 *
 * @param figures the engine's figures
 */
record EngineCrank(EngineFigures figures) {

    private static final int ROUND = 24;
    /** How far a journal reaches either side of its bulkhead; how thin a web may be. */
    private static final double JOURNAL = 1.3;
    private static final double THINNEST = 0.8;
    /** How far round a counterweight swings either way, how far past the pin's middle it reaches, in how many steps. */
    private static final double SWING = 70;
    private static final double PAST = 1.2;
    private static final int STEPS = 8;
    /** How far past what it joins a web goes round it, in how many steps. */
    private static final double CHEEK = 1;
    private static final int CHEEK_STEPS = 16;
    /** How long its nose is, and how far round, as a share of a journal; how thick its flange, and how far round. */
    private static final double NOSE = 5;
    private static final double NOSE_ROUND = 0.8;
    private static final double FLANGE = 1.2;
    private static final double FLANGE_ROUND = 1.7;
    private static final Spot AXIS = new Spot(0, 0);

    /** It. */
    Part part() {
        final CrankFigures crank = new CrankFigures(figures);
        final List<Double> mains = new BlockForm(figures).bulkheads();
        return new Crankshaft(new CrankshaftFigures(
                mains.stream().map(z -> new OnCrank.Journal(AXIS, z - JOURNAL, z + JOURNAL, crank.main())).toList(),
                cranks(crank, mains), new CrankshaftFigures.Cheeks(CHEEK, crank.main() + CHEEK, CHEEK_STEPS),
                ends(crank, mains), ROUND, new Made(figures.forged(), true)))
                .part(figures.name() + " crankshaft", points(crank, mains),
                        figures.twin() ? new EngineParts.SplitPinCrankshaft() : new EngineParts.Crankshaft());
    }

    private List<Point> points(final CrankFigures crank, final List<Double> mains) {
        final List<Point> points = new ArrayList<>();
        for (int j = 0; j < mains.size(); j++) {
            points.add(new Point("main " + (j + 1), new Vec3(0, 0, mains.get(j))));
        }
        for (int b = 0; b < figures.banks(); b++) {
            for (int k = 0; k < figures.perBank(); k++) {
                points.add(new Point("pin " + (b + 1) + "." + (k + 1), crank.pin(b, k)));
            }
            if (b >= figures.chains()) {
                continue;
            }
            points.add(new Point("sprocket, bank " + (b + 1), new Vec3(0, 0, new ChainFigures(figures, b).plane())));
        }
        return points;
    }

    private List<CrankshaftFigures.Throwing> cranks(final CrankFigures crank, final List<Double> mains) {
        final List<CrankshaftFigures.Throwing> all = new ArrayList<>();
        for (int k = 0; k < figures.perBank(); k++) {
            if (figures.boxer()) {
                all.add(throwOf(crank, mains, k, 0, 0));
                all.add(throwOf(crank, mains, k, 1, 1));
            } else {
                all.add(throwOf(crank, mains, k, 0, crank.split() ? 1 : 0));
            }
        }
        return all;
    }

    /** Its nose, its sprockets, and its last journal carried on to its flange. */
    private List<OnCrank> ends(final CrankFigures crank, final List<Double> mains) {
        final List<OnCrank> all = new ArrayList<>(List.of(
                new OnCrank.Journal(AXIS, -NOSE, mains.getFirst(), crank.main() * NOSE_ROUND)));
        for (int b = 0; b < figures.chains(); b++) {
            final ChainFigures chain = new ChainFigures(figures, b);
            all.add(round -> new Sprocket(chain.crankTeeth(), chain.crank(), ChainFigures.WIDE + 0.2)
                    .mesh(new Vec3(0, 0, chain.plane()), 0));
        }
        final double end = figures.length();
        all.add(new OnCrank.Journal(AXIS, mains.getLast(), end + FLANGE, crank.main()));
        all.add(new OnCrank.Journal(AXIS, end, end + FLANGE, crank.main() * FLANGE_ROUND));
        return all;
    }

    /**
     * The throw cylinder {@code k}'s pins of banks {@code first} to {@code last} make: each pin, and a web each side of
     * them all, out from the journals either side.
     */
    private CrankshaftFigures.Throwing throwOf(final CrankFigures crank, final List<Double> mains, final int k,
                                               final int first, final int last) {
        final List<OnCrank.Journal> pins = new ArrayList<>();
        for (int b = first; b <= last; b++) {
            final double[] span = crank.span(b, k);
            final Vec3 pin = crank.pin(b, k);
            pins.add(new OnCrank.Journal(new Spot(pin.x(), pin.y()), span[0], span[1], crank.pin()));
        }
        final double front = crank.span(first, k)[0];
        final double rear = crank.span(last, k)[1];
        final double before = mains.stream().filter(z -> z < front).mapToDouble(z -> z + JOURNAL).max()
                .orElse(front - THINNEST);
        final double after = mains.stream().filter(z -> z > rear).mapToDouble(z -> z - JOURNAL).min()
                .orElse(rear + THINNEST);
        return new CrankshaftFigures.Throwing(pins, List.of(
                new CrankshaftFigures.Web(pins.getFirst(), Math.min(before, front - THINNEST), front,
                        Optional.of(opposite(crank, crank.angle(first, k)))),
                new CrankshaftFigures.Web(pins.getLast(), rear, Math.max(after, rear + THINNEST),
                        Optional.of(opposite(crank, crank.angle(last, k))))));
    }

    /** The weight opposite a pin at {@code angle}. */
    private CrankshaftFigures.Weight opposite(final CrankFigures crank, final double angle) {
        return new CrankshaftFigures.Weight(Math.toRadians(angle) + Math.PI, SWING, crank.throwing() + PAST, STEPS);
    }
}
