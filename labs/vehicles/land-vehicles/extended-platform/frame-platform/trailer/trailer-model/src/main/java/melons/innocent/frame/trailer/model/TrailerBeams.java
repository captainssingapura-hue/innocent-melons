package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.Gooseneck;
import melons.innocent.frame.trailer.spec.IBeamSize;
import melons.innocent.frame.trailer.spec.SideCorner;
import melons.innocent.frame.trailer.spec.SlidingAxleFrame;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What runs along a container trailer: on each side its main beam, the shallow one of its neck, the plate those two
 * are welded to, the strap under the step, what stiffens their webs, and the strip round the holes in the main ones.
 * Rolled or welded, each beam is made of its two flanges and its web between them, a rolled one's fillets left out.
 *
 * @param frame the frame they are of
 */
record TrailerBeams(ContainerTrailerFrame frame) {

    static final String STRAP = "neck strap";
    static final String JOINT = "neck joint plate";
    static final String NECK_STIFFENER = "neck beam stiffener";
    static final String STIFFENER = "main beam stiffener ";
    static final String STRIP = "hole strip";
    private static final int ROUND = 24;
    /** How far within its flanges' edges a stiffener ends. */
    private static final double WITHIN = 0.3;

    List<TrailerPiece> pieces() {
        final List<TrailerPiece> all = new ArrayList<>(List.of(main(), neck(), strap(), joint(), strip()));
        final List<Double> stiffened = frame.stiffened();
        for (int k = 0; k < stiffened.size(); k++) {
            final double at = stiffened.get(k);
            all.add(at > slide().stripFrom().along() && at < slide().stripTo().along() ? parted(STIFFENER + (k + 1), at)
                    : stiffener(STIFFENER + (k + 1), at, frame.beam(), frame.bottom(), web()));
        }
        all.add(stiffener(NECK_STIFFENER, frame.neckStiffened(), frame.neck(), frame.level(), neckWeb()));
        return all;
    }

    /** How thick the main beams' webs are, and the neck's. */
    double web() {
        return thick(new FrameParts.IBeamRail());
    }

    double neckWeb() {
        return thick(new FrameParts.NeckRail());
    }

    /** Where the main beam begins, behind the plate it is welded to. */
    double begins() {
        return frame.gooseneck().joint() - thick(new FrameParts.NeckJoint());
    }

    /** One of the main beams, the rear bolster's notch out of its end. */
    private TrailerPiece main() {
        final double flange = frame.beam().flange();
        final double low = frame.bottom() + flange;
        final double high = frame.top() - flange;
        final double rear = frame.rear().front();
        final double notch = frame.rear().bottom();
        final List<Spot> web = List.of(new Spot(begins(), low), new Spot(begins(), high), new Spot(rear, high),
                new Spot(rear, notch), new Spot(frame.end(), notch), new Spot(frame.end(), low));
        return new TrailerPiece(ContainerTrailerFrame.MAIN, new FrameParts.IBeamRail(), true,
                level(frame.beam(), high, rear, begins()), level(frame.beam(), frame.bottom(), frame.end(), begins()),
                new Slabs().across(web, webHoles(), frame.out() - web() / 2, frame.out() + web() / 2));
    }

    /** The strip outside its web, with the same holes. */
    private TrailerPiece strip() {
        final double face = frame.out() + web() / 2;
        final SideCorner from = slide().stripFrom();
        final SideCorner to = slide().stripTo();
        return new TrailerPiece(STRIP, new FrameParts.HoleStrip(), true, new Slabs().across(new Slabs().oblong(
                from.along(), to.along(), from.high(), to.high()), holes(), face, face
                + thick(new FrameParts.HoleStrip())));
    }

    /** Those its axles are pinned in, and the one the landing legs' shaft goes through. */
    private List<List<Spot>> webHoles() {
        final List<List<Spot>> all = new ArrayList<>(holes());
        all.add(new TrailerLegBrackets(frame).hole());
        return all;
    }

    private List<List<Spot>> holes() {
        return slide().holes().stream().map(at -> new Outlines(ROUND).circle(new Spot(at, slide().holesUp()),
                SlidingAxleFrame.HOLE)).toList();
    }

    private SlidingAxleFrame slide() {
        return frame.axleFrame();
    }

    /** One of the neck's, its lower flange bent down behind to the main beam's. */
    private TrailerPiece neck() {
        final IBeamSize size = frame.neck();
        final Gooseneck neck = frame.gooseneck();
        final double high = frame.level() + size.high() - size.flange();
        final BentStrip under = new BentStrip(stepped(neck.front(), neck.joint()), -size.flange());
        final List<Spot> web = new ArrayList<>(under.other());
        web.add(new Spot(neck.joint(), high));
        web.add(new Spot(neck.front(), high));
        return new TrailerPiece(ContainerTrailerFrame.NECK, new FrameParts.NeckRail(), true,
                level(size, high, neck.joint(), neck.front()), upright(under.outline(), size.wide()),
                upright(web, neckWeb()));
    }

    private TrailerPiece strap() {
        final Gooseneck neck = frame.gooseneck();
        return new TrailerPiece(STRAP, new FrameParts.NeckStrap(), true, upright(new BentStrip(stepped(
                neck.strapFrom(), neck.strapTo()), thick(new FrameParts.NeckStrap())).outline(), neck.strapWide()));
    }

    /** The plate between the two, and its corner on the main beam. */
    private TrailerPiece joint() {
        final Gooseneck neck = frame.gooseneck();
        final double thick = thick(new FrameParts.NeckJoint());
        final double wide = frame.neck().wide() / 2;
        final Mesh plate = new Slabs().box(new Vec3(frame.out() - wide, frame.bottom(), begins()),
                new Vec3(frame.out() + wide, frame.level() + frame.neck().high(), neck.joint()));
        return new TrailerPiece(JOINT, new FrameParts.NeckJoint(), true, plate, upright(List.of(
                new Spot(begins(), frame.top()), new Spot(begins(), frame.top() + neck.cornerUp()),
                new Spot(begins() - neck.corner(), frame.top())), thick));
    }

    /** One of the main beam's where the strip is: a piece under that and a piece over it. */
    private TrailerPiece parted(final String name, final double along) {
        final double half = thick(new FrameParts.RailStiffener()) / 2;
        final double in = frame.out() + web() / 2;
        final double far = frame.out() + frame.beam().wide() / 2 - WITHIN;
        return new TrailerPiece(name, new FrameParts.RailStiffener(), true, new Slabs().box(new Vec3(in,
                slide().stripTo().high(), along - half), new Vec3(far, frame.top() - frame.beam().flange(),
                along + half)), new Slabs().box(new Vec3(in, frame.bottom() + frame.beam().flange(), along - half),
                        new Vec3(far, slide().stripFrom().high(), along + half)));
    }

    private TrailerPiece stiffener(final String name, final double along, final IBeamSize beam, final double bottom,
                                   final double web) {
        final double half = thick(new FrameParts.RailStiffener()) / 2;
        return new TrailerPiece(name, new FrameParts.RailStiffener(), true, new Slabs().box(
                new Vec3(frame.out() + web / 2, bottom + beam.flange(), along - half),
                new Vec3(frame.out() + beam.wide() / 2 - WITHIN, bottom + beam.high() - beam.flange(), along + half)));
    }

    /** The line under the neck, down the step and on under the main beam, from {@code from} back to {@code to}. */
    private List<Spot> stepped(final double from, final double to) {
        final Gooseneck neck = frame.gooseneck();
        return List.of(new Spot(from, frame.level()), new Spot(neck.knee(), frame.level()),
                new Spot(neck.foot(), frame.bottom()), new Spot(to, frame.bottom()));
    }

    /** A flange lying level, its underside at {@code low}. */
    private Mesh level(final IBeamSize beam, final double low, final double back, final double front) {
        return new Slabs().box(new Vec3(frame.out() - beam.wide() / 2, low, back),
                new Vec3(frame.out() + beam.wide() / 2, low + beam.flange(), front));
    }

    /** What is {@code drawn} from the side, {@code wide} across about the beam's middle. */
    private Mesh upright(final List<Spot> drawn, final double wide) {
        return new Slabs().across(drawn, frame.out() - wide / 2, frame.out() + wide / 2);
    }

    private double thick(final Leaf<?> kind) {
        return frame.thick().of(kind);
    }
}
