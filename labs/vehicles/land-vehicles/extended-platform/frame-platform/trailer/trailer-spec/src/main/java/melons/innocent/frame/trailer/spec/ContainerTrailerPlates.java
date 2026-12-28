package melons.innocent.frame.trailer.spec;

import melons.innocent.frame.existences.FrameParts;

import java.util.ArrayList;
import java.util.List;

/**
 * The flat plates in a container trailer's frame: over every other of its main crossmembers and under those over the
 * axles, broad at the beam, and from its beams to its bolsters' ends. Read off the same drawing as the frame's.
 *
 * @param frame the frame they are in
 */
public record ContainerTrailerPlates(ContainerTrailerFrame frame) {

    /** How far along the beam one over a crossmember reaches, and how far in along that. */
    private static final double ALONG = 20;
    private static final double IN = 15;
    /** The same of one under a crossmember, as long each side of it. */
    private static final double UNDER_ALONG = 25;
    private static final double UNDER_IN = 17;
    /** How far out the bolsters' plates reach, and where they end at the beam. */
    private static final double FRONT_OUT = 104;
    private static final double FRONT_BACK = 65.2;
    private static final double REAR_OUT = 97.9;
    private static final double REAR_FRONT = -1448;

    /** Those that tie its crossmembers to its main beams. */
    public List<LevelPlate> corners() {
        final double web = web(-1);
        final List<LevelPlate> plates = new ArrayList<>();
        final List<CrossChannel> bars = frame.mainBars();
        for (int k = 1; k < bars.size(); k++) {
            final CrossChannel bar = bars.get(k);
            if (bar.name().startsWith("rear")) {
                final double middle = (bar.along() + bar.behind()) / 2;
                plates.add(new LevelPlate(bar.name() + " plate", new FrameParts.CrossmemberGusset(), bar.name(),
                        List.of(new PlateCorner(web, middle + UNDER_ALONG / 2), new PlateCorner(web, middle
                                - UNDER_ALONG / 2), new PlateCorner(web - UNDER_IN, bar.behind()),
                                new PlateCorner(web - UNDER_IN, bar.along())), bar.bottom(), false));
            } else if (k % 2 == 1) {
                plates.add(new LevelPlate(bar.name() + " plate", new FrameParts.CrossmemberGusset(), bar.name(),
                        List.of(new PlateCorner(web, bar.along()), new PlateCorner(web, bar.along() - ALONG),
                                new PlateCorner(web - IN, bar.behind()), new PlateCorner(web - IN, bar.along())),
                        bar.top(), true));
            }
        }
        return plates;
    }

    /** From the neck's beams to the front bolster, level with their top. */
    public LevelPlate front() {
        final double edge = frame.out() + frame.neck().wide() / 2;
        final double at = frame.front().back();
        return new LevelPlate("front bolster plate", new FrameParts.BolsterGusset(), ContainerBolster.FRONT,
                List.of(new PlateCorner(edge, at), new PlateCorner(FRONT_OUT, at), new PlateCorner(edge, FRONT_BACK)),
                frame.level() + frame.neck().high(), false);
    }

    /** From the main beams, under their top flange, to the rear bolster. */
    public LevelPlate rear() {
        final double web = web(1);
        final double at = frame.rear().front();
        return new LevelPlate("rear bolster plate", new FrameParts.BolsterGusset(), ContainerBolster.REAR,
                List.of(new PlateCorner(web, at), new PlateCorner(REAR_OUT, at), new PlateCorner(web, REAR_FRONT)),
                frame.top() - frame.beam().flange(), false);
    }

    /** How far out the main beam's web's face is: its outer one for one, its inner for less than nought. */
    private double web(final int side) {
        return frame.out() + side * frame.thick().of(new FrameParts.IBeamRail()) / 2;
    }
}
