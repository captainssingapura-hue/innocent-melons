package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerBolster;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.CouplerDeck;
import melons.innocent.frame.trailer.spec.CrossChannel;
import melons.innocent.frame.trailer.spec.Gooseneck;
import melons.innocent.frame.trailer.spec.LevelPlate;
import melons.innocent.frame.trailer.spec.SlantBrace;
import melons.innocent.parts.core.Joining;

import java.util.ArrayList;
import java.util.List;

/**
 * How the pieces of a container trailer's frame are joined, each to each at one place where they touch: from its
 * coupler's plate out.
 *
 * @param frame the frame
 */
record TrailerWelds(ContainerTrailerFrame frame) {

    private static final String NECK = ContainerTrailerFrame.NECK;
    private static final String MAIN = ContainerTrailerFrame.MAIN;

    List<TrailerWeld> all() {
        final List<TrailerWeld> all = new ArrayList<>(neck());
        all.addAll(step());
        for (final CrossChannel bar : frame.neckBars()) {
            all.add(new TrailerWeld(NECK, bar.name(), end(bar, bars().neckReach())));
        }
        for (final CrossChannel bar : frame.mainBars()) {
            all.add(new TrailerWeld(MAIN, bar.name(), end(bar, bars().reach())));
        }
        all.addAll(rear());
        all.addAll(new TrailerLegBrackets(frame).welds());
        all.addAll(new TrailerLegs(frame).welds());
        all.addAll(new TrailerGuard(frame).welds());
        all.addAll(new TrailerLamps(frame).welds());
        all.addAll(new TrailerSlide(frame).welds());
        all.addAll(braces());
        bars().plates().forEach(plate -> all.addAll(plate(plate)));
        return all;
    }

    /** The coupler, the neck on it and the front bolster. */
    private List<TrailerWeld> neck() {
        final CouplerDeck deck = frame.coupler();
        final ContainerBolster front = frame.front();
        return List.of(new TrailerWeld(TrailerCoupler.PLATE, NECK, new Vec3(frame.out(), frame.level(), 0)),
                new TrailerWeld(TrailerCoupler.PLATE, TrailerCoupler.STIFFENER, new Vec3(0, frame.level(),
                        deck.hats().front() - 1)),
                new TrailerWeld(TrailerCoupler.PLATE, TrailerCoupler.PIN, new Vec3(5, frame.level(), 0),
                        Joining.BOLTED),
                new TrailerWeld(TrailerCoupler.PLATE, front.name(), new Vec3(0, frame.level() - 0.1, front.back())),
                new TrailerWeld(NECK, front.name(), new Vec3(frame.out(), frame.level() + frame.neck().flange() / 2,
                        front.back())),
                new TrailerWeld(front.name(), TrailerBolsters.PIN, new Vec3(front.locks(), front.lockUp() - 2.2,
                        front.back() + 0.1), Joining.SLIDING));
    }

    /** The neck's step down to the main beams, and what stiffens both. */
    private List<TrailerWeld> step() {
        final Gooseneck neck = frame.gooseneck();
        final double middle = (frame.top() + frame.bottom()) / 2;
        final List<TrailerWeld> all = new ArrayList<>(List.of(
                new TrailerWeld(NECK, TrailerBeams.STRAP, new Vec3(frame.out(), frame.level(), neck.knee() + 50)),
                new TrailerWeld(NECK, TrailerBeams.JOINT, new Vec3(frame.out(), middle, neck.joint())),
                new TrailerWeld(TrailerBeams.JOINT, MAIN, new Vec3(frame.out(), middle, beams().begins())),
                new TrailerWeld(MAIN, TrailerBeams.STRAP, new Vec3(frame.out(), frame.bottom(), neck.strapTo() + 20)),
                new TrailerWeld(NECK, TrailerBeams.NECK_STIFFENER, new Vec3(frame.out() + beams().neckWeb() / 2,
                        frame.level() + frame.neck().high() / 2, frame.neckStiffened()))));
        all.add(new TrailerWeld(MAIN, TrailerBeams.STRIP, new Vec3(frame.out() + beams().web() / 2,
                frame.axleFrame().stripTo().high() - 0.5, frame.axleFrame().stripTo().along() - 1)));
        final List<Double> stiffened = frame.stiffened();
        for (int k = 0; k < stiffened.size(); k++) {
            all.add(new TrailerWeld(MAIN, TrailerBeams.STIFFENER + (k + 1), new Vec3(frame.out() + beams().web() / 2,
                    middle, stiffened.get(k))));
        }
        return all;
    }

    /** The rear bolster in the main beams' notches, its plate and its locks. */
    private List<TrailerWeld> rear() {
        final ContainerBolster rear = frame.rear();
        return List.of(new TrailerWeld(MAIN, rear.name(), new Vec3(frame.out(), rear.bottom(), rear.middle())),
                new TrailerWeld(rear.name(), TrailerBolsters.TOP, new Vec3(0, rear.top()
                        - new TrailerBolsters(frame).cover(), rear.front() - 0.1)),
                new TrailerWeld(TrailerBolsters.TOP, TrailerBolsters.LOCK, new Vec3(rear.locks(), rear.top(),
                        rear.middle())));
    }

    /** Each brace by its hind end, in the corner between its beam and the crossmember or bolster behind it. */
    private List<TrailerWeld> braces() {
        final List<String> behind = new ArrayList<>(frame.mainBars().stream().map(CrossChannel::name).toList());
        behind.add(ContainerBolster.REAR);
        final List<SlantBrace> braces = frame.braces();
        final int first = behind.size() - braces.size();
        final List<TrailerWeld> all = new ArrayList<>();
        for (int k = 0; k < braces.size(); k++) {
            final SlantBrace brace = braces.get(k);
            all.add(new TrailerWeld(behind.get(first + k), brace.name(), new Vec3((brace.right() ? -1 : 1)
                    * bars().reach(), brace.top() - brace.deep() / 2, brace.back())));
        }
        return all;
    }

    /** A level plate by its edge to its beam, and to what else it ties to that. */
    private List<TrailerWeld> plate(final LevelPlate plate) {
        final double thick = thick(plate.kind());
        final double middle = plate.level() + (plate.over() ? thick / 2 : -thick / 2);
        final double edge = plate.corners().getFirst().out();
        final String beam = plate.to().equals(ContainerBolster.FRONT) ? NECK : MAIN;
        final double along = (plate.corners().getFirst().along() + plate.corners().get(plate.kind()
                instanceof FrameParts.BolsterGusset ? 2 : 1).along()) / 2;
        final List<TrailerWeld> all = new ArrayList<>(List.of(new TrailerWeld(beam, plate.name(), new Vec3(edge,
                middle, along))));
        frame.mainBars().stream().filter(bar -> bar.name().equals(plate.to())).findFirst().ifPresentOrElse(
                bar -> all.add(new TrailerWeld(plate.to(), plate.name(), new Vec3(edge - 5, plate.level(),
                        bar.along() - 0.1))),
                () -> all.add(new TrailerWeld(plate.to(), plate.name(), new Vec3(edge + 10, middle,
                        plate.corners().getFirst().along()))));
        return all;
    }

    /** The middle of the right end of a crossmember's web. */
    private Vec3 end(final CrossChannel bar, final double reach) {
        return new Vec3(reach, (bar.top() + bar.bottom()) / 2, bar.along() - 0.1);
    }

    private TrailerBars bars() {
        return new TrailerBars(frame);
    }

    private TrailerBeams beams() {
        return new TrailerBeams(frame);
    }

    private double thick(final Leaf<?> kind) {
        return frame.thick().of(kind);
    }
}
