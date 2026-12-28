package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Coil;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.CrossChannel;
import melons.innocent.frame.trailer.spec.SlideHanger;
import melons.innocent.frame.trailer.spec.SlidingAxleFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * What a container trailer's axles hang in and slide with: its two channels and what is across between them; at each
 * hanger a plate clipped over the main beam's flange, a pad on it; and the pin each side that holds it where it is, in
 * its housing.
 *
 * @param frame the frame it is under
 */
record TrailerSlide(ContainerTrailerFrame frame) {

    static final String RAIL = "axle frame rail";
    static final String PLATE = " slide plate";
    static final String PAD = " slide pad";
    static final String HOUSING = "slide pin housing";
    static final String PIN = "slide pin";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    /** How far within the main beam's flanges' edges a pad ends, and beyond them its plate. */
    private static final double WITHIN = 0.4;
    private static final double PAST = 0.9;
    /** A plate's clip: how thick it is, how far off the flange, how far over it, how long. */
    private static final double CLIP = 0.9;
    private static final double OFF = 0.15;
    private static final double OVER = 2;
    private static final double CLIP_HALF = 5;
    /** The housing: where its two plates are, how broad each is at its foot and at its top, how far round its tube. */
    private static final double INNER = 32.5;
    private static final double OUTER = 38;
    private static final double FOOT = 6;
    private static final double HEAD = 3.4;
    private static final double TUBE = 3;
    /** The pin: from where to where, how far round, and the collar its spring pushes on. */
    private static final double FROM = 24.8;
    private static final double TO = 48;
    private static final double THICK = 2.05;
    private static final double COLLAR = 3;
    private static final double COLLAR_LONG = 1;

    List<TrailerPiece> pieces() {
        final List<TrailerPiece> all = new ArrayList<>(List.of(rail()));
        final SlidingAxleFrame is = frame.axleFrame();
        is.bars().forEach(bar -> all.add(bar(bar)));
        is.hangers().forEach(hanger -> {
            all.add(plate(hanger));
            all.add(pad(hanger));
            all.add(new TrailerHanger(frame, hanger).piece());
        });
        all.add(housing());
        all.add(pin());
        return all;
    }

    /** How they are joined to the main beams, and each to the next. */
    List<TrailerWeld> welds() {
        final SlidingAxleFrame is = frame.axleFrame();
        final List<TrailerWeld> all = new ArrayList<>();
        for (final SlideHanger hanger : is.hangers()) {
            final String plate = hanger.name() + PLATE;
            final double on = is.high() + thick(new FrameParts.SlidePlate());
            all.add(new TrailerWeld(ContainerTrailerFrame.MAIN, hanger.name() + PAD, new Vec3(frame.out(),
                    frame.bottom(), hanger.along()), Joining.SLIDING));
            all.add(new TrailerWeld(hanger.name() + PAD, plate, new Vec3(frame.out(), on, hanger.along()),
                    Joining.BOLTED));
            all.add(new TrailerWeld(plate, hanger.name(), new Vec3(frame.out() + TrailerHanger.IN + 0.1, is.high(),
                    hanger.along())));
            all.add(new TrailerWeld(plate, RAIL, new Vec3(is.out() - 1, is.high(), hanger.along())));
        }
        for (final CrossChannel bar : is.bars()) {
            all.add(new TrailerWeld(RAIL, bar.name(), new Vec3(within(), bar.top() - 0.1, bar.along() - 2)));
        }
        all.add(new TrailerWeld(is.hangers().getFirst().name() + PLATE, HOUSING, new Vec3(OUTER - 0.1, is.high()
                + thick(new FrameParts.SlidePlate()), is.pin())));
        all.add(new TrailerWeld(ContainerTrailerFrame.MAIN, PIN, new Vec3(frame.out(), is.holesUp() - THICK, is.pin()),
                Joining.SLIDING));
        return all;
    }

    private TrailerPiece rail() {
        final SlidingAxleFrame is = frame.axleFrame();
        return new TrailerPiece(RAIL, new FrameParts.SlideRail(), true, new Slabs().along(new Slabs().channel(is.out(),
                is.edge(), is.low(), is.high(), thick(new FrameParts.SlideRail())), List.of(), is.back(), is.front()));
    }

    /** One across, between the channels' webs: its middle on top, its flanges down. */
    private TrailerPiece bar(final CrossChannel bar) {
        final double thick = thick(new FrameParts.ChannelCrossmember());
        final double top = bar.top();
        final double low = bar.bottom();
        final double in = bar.behind() + thick;
        final double far = bar.along() - thick;
        return new TrailerPiece(bar.name(), new FrameParts.ChannelCrossmember(), false, new Slabs().across(List.of(
                new Spot(bar.behind(), low), new Spot(bar.behind(), top), new Spot(bar.along(), top),
                new Spot(bar.along(), low), new Spot(far, low), new Spot(far, top - thick),
                new Spot(in, top - thick), new Spot(in, low)), -within(), within()));
    }

    /** Over a hanger and the channel beside it, a hook up between the main beams over the inner edge of a flange. */
    private TrailerPiece plate(final SlideHanger hanger) {
        final SlidingAxleFrame is = frame.axleFrame();
        final double top = is.high() + thick(new FrameParts.SlidePlate());
        final double edge = frame.out() - frame.beam().wide() / 2;
        final double under = frame.bottom() + frame.beam().flange() + OFF;
        final Slabs slabs = new Slabs();
        return new TrailerPiece(hanger.name() + PLATE, new FrameParts.SlidePlate(), true, slabs.box(new Vec3(is.edge(),
                is.high(), hanger.along() - hanger.half()), new Vec3(frame.out() + frame.beam().wide() / 2 + PAST, top,
                hanger.along() + hanger.half())), slabs.along(List.of(new Spot(edge - OFF - CLIP, top),
                new Spot(edge - OFF, top), new Spot(edge - OFF, under), new Spot(edge + OVER, under),
                new Spot(edge + OVER, under + CLIP), new Spot(edge - OFF - CLIP, under + CLIP)), List.of(),
                hanger.along() - CLIP_HALF, hanger.along() + CLIP_HALF));
    }

    private TrailerPiece pad(final SlideHanger hanger) {
        final double half = frame.beam().wide() / 2 - WITHIN;
        return new TrailerPiece(hanger.name() + PAD, new FrameParts.SlidePad(), Group.FRAME, new Made(Material.PLASTIC,
                true), true, new LinkedHashMap<>(), List.of(new Slabs().box(new Vec3(frame.out() - half,
                frame.axleFrame().high() + thick(new FrameParts.SlidePlate()), hanger.along() - hanger.half()),
                new Vec3(frame.out() + half, frame.bottom(), hanger.along() + hanger.half()))));
    }

    /** Two upright plates on the front slide plate, a tube between them. */
    private TrailerPiece housing() {
        final SlidingAxleFrame is = frame.axleFrame();
        final double thick = thick(new FrameParts.SlidePinHousing());
        final double low = is.high() + thick(new FrameParts.SlidePlate());
        final double up = is.holesUp();
        final List<Spot> drawn = List.of(new Spot(is.pin() - FOOT, low), new Spot(is.pin() + FOOT, low),
                new Spot(is.pin() + HEAD, up + HEAD), new Spot(is.pin() - HEAD, up + HEAD));
        final List<List<Spot>> hole = List.of(new Outlines(ROUND).circle(new Spot(is.pin(), up),
                SlidingAxleFrame.HOLE));
        final double from = INNER + thick;
        final double to = OUTER - thick;
        return new TrailerPiece(HOUSING, new FrameParts.SlidePinHousing(), true,
                new Slabs().across(drawn, hole, INNER, from), new Slabs().across(drawn, hole, to, OUTER),
                new Sleeve(new Vec3((from + to) / 2, up, is.pin()), ACROSS, to - from, TUBE, SlidingAxleFrame.HOLE,
                        ROUND).mesh());
    }

    /** The pin home in its hole, its collar, and the spring between that and the housing. */
    private TrailerPiece pin() {
        final SlidingAxleFrame is = frame.axleFrame();
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> forms = List.of(shapes.drum(pinned(FROM), pinned(TO), THICK),
                new Sleeve(pinned(FROM + 0.3 + COLLAR_LONG / 2), ACROSS, COLLAR_LONG, COLLAR, THICK, ROUND).mesh(),
                new Coil(pinned(FROM + 0.35 + COLLAR_LONG), pinned(INNER - 0.05), 2.45, 0.3, 5).mesh(shapes));
        return new TrailerPiece(PIN, new FrameParts.SlidePin(), Group.COUPLING, true, forms);
    }

    private Vec3 pinned(final double out) {
        return new Vec3(out, frame.axleFrame().holesUp(), frame.axleFrame().pin());
    }

    /** How far out the inner faces of its channels' webs are. */
    private double within() {
        return frame.axleFrame().out() - thick(new FrameParts.SlideRail());
    }

    private double thick(final Leaf<?> kind) {
        return frame.thick().of(kind);
    }
}
