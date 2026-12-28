package melons.innocent.frame.trailer.spec;

import melons.innocent.frame.existences.FrameParts;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The frame under a container trailer's main beams that its two axles hang in, said as figures: two channels,
 * crossmembers between them, and at three places plates that slide under the beams, a spring hanger under each. It is
 * held where it is by a pin each side through one of a row of holes in the beams, and slides forward from its rearmost
 * place a hole at a time. How far apart its axles are is published; where its hangers, its holes and its channels are,
 * and how its hangers are shaped, is read off the maker's drawing, to a centimetre or so. Chosen: what its springs'
 * ends slide under, alike at all three hangers; its plates and pads; how thick all of it is.
 *
 * @param frame the frame it is under, which says how many holes forward it is
 */
public record SlidingAxleFrame(ContainerTrailerFrame frame) {

    /** How many holes there are, how far one is from the next, and how far round. */
    public static final int HOLES = 22;
    public static final double PITCH = 10.16;
    public static final double HOLE = 2.1;
    private static final double LAST_HOLE = -1251.8;
    private static final double HOLES_UP = 7;
    /** The strip that doubles the web there: how far beyond its end holes it reaches, and each way of their line. */
    private static final double STRIP_PAST = 6;
    private static final double STRIP_HALF = 4.25;
    /** Where the middle between the axles is, how far each is from there, and from that its springs' ends. */
    private static final double MIDDLE = -1362.3;
    private static final double APART = 124.46;
    private static final double CAM_OUT = 47;
    private static final double CAM_UP = 84.6;
    private static final double CAM = 3;
    /** Its channels: how far out, how wide, how high their bottom is, and where they begin and end. */
    private static final double OUT = 38.2;
    private static final double WIDE = 7.2;
    private static final double LOW = 73.8;
    private static final double FRONT = -1233.9;
    private static final double BACK = -1488;
    private static final double BAR_HALF = 8.5;
    private static final double BAR_HIGH = 14;
    /** A radius rod's bolt, and the lever's. */
    private static final double BOLT = 1.3;
    private static final double PIVOT = 1.9;
    private static final double REST = 1.6;

    /** How far forward it is from its rearmost place. */
    private double forward() {
        return frame.slid() * PITCH;
    }

    /** Where its two axles' middles are along the frame, the first first. */
    public List<Double> axles() {
        final double middle = MIDDLE + forward();
        return List.of(middle + APART / 2, middle - APART / 2);
    }

    /** Where the holes are along the main beams, from the rear; how high; and where its pins are, in one of them. */
    public List<Double> holes() {
        return IntStream.range(0, HOLES).mapToObj(k -> LAST_HOLE + k * PITCH).toList();
    }

    public double holesUp() {
        return frame.bottom() + HOLES_UP;
    }

    public double pin() {
        return LAST_HOLE + forward();
    }

    /** The strip round the holes, from its lowest hind corner to its highest front one. */
    public SideCorner stripFrom() {
        return new SideCorner(LAST_HOLE - STRIP_PAST, holesUp() - STRIP_HALF);
    }

    public SideCorner stripTo() {
        return new SideCorner(holes().getLast() + STRIP_PAST, holesUp() + STRIP_HALF);
    }

    /** How far out its channels' webs' outer faces are, and their flanges' edges. */
    public double out() {
        return OUT;
    }

    public double edge() {
        return OUT - WIDE;
    }

    /** How high its channels' bottom is; and their top, under the plates that slide, those on pads under the beams. */
    public double low() {
        return LOW;
    }

    public double high() {
        return frame.bottom() - frame.thick().of(new FrameParts.SlidePad())
                - frame.thick().of(new FrameParts.SlidePlate());
    }

    /** Where its channels begin and end. */
    public double front() {
        return FRONT + forward();
    }

    public double back() {
        return BACK + forward();
    }

    /** Its hangers from the front, for the first axle's springs, for the lever between, and for the second's. */
    public List<SlideHanger> hangers() {
        return List.of(ahead(), between(), behind());
    }

    /** Its crossmembers, one between each two hangers: open below, their middles over the hangers'. */
    public List<CrossChannel> bars() {
        final List<CrossChannel> bars = new ArrayList<>();
        for (final SlideHanger hanger : hangers()) {
            bars.add(new CrossChannel("axle frame crossmember " + (bars.size() + 1), hanger.along() + BAR_HALF,
                    high() - frame.thick().of(new FrameParts.SlideRail()) - 0.1, BAR_HIGH, 2 * BAR_HALF));
        }
        return bars;
    }

    /** What the end of a spring slides under at each end of the lever, how far from its pivot each way. */
    public double leverCam() {
        return APART / 2 - CAM_OUT;
    }

    private SlideHanger ahead() {
        final double pin = pin();
        return new SlideHanger("trailer's front spring hanger", pin, 8.1, List.of(new SideCorner(pin + 8.1, high()),
                new SideCorner(pin + 8.1, 84), new SideCorner(pin + 15.2, 72), new SideCorner(pin + 15.2, 69),
                new SideCorner(pin + 12.5, 67.3), new SideCorner(pin + 9, 68), new SideCorner(pin - 4, 75.5),
                new SideCorner(pin - 8.1, 83), new SideCorner(pin - 8.1, high())), List.of(
                cam(axles().getFirst() + CAM_OUT), new SlideHanger.Across(SlideHanger.REST,
                        new SideCorner(pin + 5.2, 75.7), REST), new SlideHanger.Across(SlideHanger.ROD,
                        new SideCorner(pin + 12.5, 70.5), BOLT)));
    }

    private SlideHanger between() {
        final double at = MIDDLE + forward();
        final List<SideCorner> cheek = new ArrayList<>(List.of(new SideCorner(at + 7.2, high()),
                new SideCorner(at + 6.6, 82), new SideCorner(at + 4.4, 68), new SideCorner(at + 2.6, 61.6),
                new SideCorner(at, 60.6)));
        for (int k = 3; k >= 0; k--) {
            cheek.add(new SideCorner(2 * at - cheek.get(k).along(), cheek.get(k).high()));
        }
        return new SlideHanger("trailer's middle spring hanger", at, 8.1, cheek, List.of(new SlideHanger.Across(
                SlideHanger.PIVOT, new SideCorner(at, 79.3), PIVOT), new SlideHanger.Across(SlideHanger.ROD,
                new SideCorner(at, 63.7), BOLT)));
    }

    private SlideHanger behind() {
        final double at = axles().getLast() - CAM_OUT;
        return new SlideHanger("trailer's rear spring hanger", at, 8.1, List.of(new SideCorner(at + 7.3, high()),
                new SideCorner(at + 7.3, 84), new SideCorner(at + 1.8, 72.5), new SideCorner(at - 3.4, 72.5),
                new SideCorner(at - 7.3, 84), new SideCorner(at - 7.3, high())), List.of(cam(at),
                new SlideHanger.Across(SlideHanger.REST, new SideCorner(at - 0.8, 75.2), REST)));
    }

    private SlideHanger.Across cam(final double along) {
        return new SlideHanger.Across(SlideHanger.CAM, new SideCorner(along, CAM_UP), CAM);
    }
}
