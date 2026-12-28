package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.RearGuard;
import melons.innocent.parts.forms.Spot;

import java.util.List;

/**
 * The guard behind a container trailer: from the end of each beam a post, its rear plate up over the beam's end to the
 * bolster and a trough before that under the beam; and the bar across under both.
 *
 * @param frame the frame it is of
 */
record TrailerGuard(ContainerTrailerFrame frame) {

    static final String POST = "rear guard post";
    static final String BAR = "rear guard bar";
    /** How far the rear plate comes back for each centimetre it comes down from the bolster. */
    private static final double SLOPE = 0.86;

    List<TrailerPiece> pieces() {
        return List.of(post(), bar());
    }

    List<TrailerWeld> welds() {
        final RearGuard is = frame.guard();
        return List.of(new TrailerWeld(ContainerTrailerFrame.MAIN, POST, new Vec3(is.out(), frame.bottom() + 0.1,
                frame.end())), new TrailerWeld(POST, BAR, new Vec3(is.out(), is.high(), is.front() - 0.1)));
    }

    private TrailerPiece post() {
        final RearGuard is = frame.guard();
        final double thick = frame.end() - is.back();
        final double from = is.out() - is.wide() / 2;
        final double to = is.out() + is.wide() / 2;
        final double against = frame.rear().back();
        final double inner = is.from() - (against - frame.end()) / SLOPE;
        final double up = is.from() + thick * Math.hypot(1, SLOPE) / SLOPE;
        final double outer = up - (against - is.back()) / SLOPE;
        final List<Spot> plate = List.of(new Spot(frame.end(), is.high()), new Spot(frame.end(), inner),
                new Spot(against, is.from()), new Spot(against, up), new Spot(is.back(), outer),
                new Spot(is.back(), is.high()));
        final List<Spot> trough = List.of(new Spot(from, frame.end()), new Spot(from, is.front()),
                new Spot(to, is.front()), new Spot(to, frame.end()), new Spot(to - thick, frame.end()),
                new Spot(to - thick, is.front() - thick), new Spot(from + thick, is.front() - thick),
                new Spot(from + thick, frame.end()));
        return new TrailerPiece(POST, new FrameParts.GuardPost(), true, new Slabs().across(plate, from, to),
                new Slabs().up(trough, List.of(), is.high(), frame.bottom()));
    }

    private TrailerPiece bar() {
        final RearGuard is = frame.guard();
        return new TrailerPiece(BAR, new FrameParts.GuardBar(), false, new Slabs().across(new Slabs().channel(is.bar(),
                is.back(), is.low(), is.high(), frame.thick().of(new FrameParts.GuardBar())), -is.half(), is.half()));
    }
}
