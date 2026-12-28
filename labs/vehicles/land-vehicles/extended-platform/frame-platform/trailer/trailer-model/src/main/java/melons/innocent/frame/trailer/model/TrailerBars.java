package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.ContainerTrailerPlates;
import melons.innocent.frame.trailer.spec.CrossChannel;
import melons.innocent.frame.trailer.spec.LevelPlate;
import melons.innocent.frame.trailer.spec.SlantBrace;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What is between a container trailer's beams, and the flat plates that tie it, and the bolsters, to them.
 *
 * @param frame the frame they are of
 */
record TrailerBars(ContainerTrailerFrame frame) {

    List<TrailerPiece> pieces() {
        final List<TrailerPiece> all = new ArrayList<>();
        frame.neckBars().forEach(bar -> all.add(bar(bar, neckReach())));
        frame.mainBars().forEach(bar -> all.add(bar(bar, reach())));
        frame.braces().forEach(brace -> all.add(brace(brace)));
        plates().forEach(plate -> all.add(plate(plate)));
        return all;
    }

    /** All its level plates. */
    List<LevelPlate> plates() {
        final ContainerTrailerPlates plates = new ContainerTrailerPlates(frame);
        final List<LevelPlate> all = new ArrayList<>(plates.corners());
        all.add(plates.front());
        all.add(plates.rear());
        return all;
    }

    /** How far out the inner faces of the main beams' webs are, and of the neck's. */
    double reach() {
        return frame.out() - new TrailerBeams(frame).web() / 2;
    }

    double neckReach() {
        return frame.out() - new TrailerBeams(frame).neckWeb() / 2;
    }

    private TrailerPiece bar(final CrossChannel bar, final double reach) {
        return new TrailerPiece(bar.name(), new FrameParts.ChannelCrossmember(), false, new Slabs().across(
                new Slabs().channel(bar.along(), bar.behind(), bar.bottom(), bar.top(), thick()), -reach, reach));
    }

    /** One made straight across and then slanted, its flanges down, each end cut to lie on its beam's web. */
    private TrailerPiece brace(final SlantBrace brace) {
        final double thick = frame.thick().of(new FrameParts.DiagonalBrace());
        final double cut = brace.cut(2 * reach());
        final double low = brace.top() - brace.deep();
        final double sheet = thick * cut / brace.wide();
        final double half = cut / 2;
        final List<Spot> drawn = List.of(new Spot(-half, low), new Spot(-half, brace.top()),
                new Spot(half, brace.top()), new Spot(half, low), new Spot(half - sheet, low),
                new Spot(half - sheet, brace.top() - thick), new Spot(sheet - half, brace.top() - thick),
                new Spot(sheet - half, low));
        final double way = (brace.front() - brace.back() - cut) / (2 * reach()) * (brace.right() ? 1 : -1);
        return new TrailerPiece(brace.name(), new FrameParts.DiagonalBrace(), false, slanted(new Slabs().across(drawn,
                -reach(), reach()), way, (brace.front() + brace.back()) / 2));
    }

    /** {@code straight} with what is further out put further ahead, by {@code way}, all of it about {@code along}. */
    private Mesh slanted(final Mesh straight, final double way, final double along) {
        return new Mesh(straight.points().stream().map(p -> new Vec3(p.x(), p.y(), p.z() + way * p.x() + along))
                .toList(), straight.facings().stream().map(f -> new Vec3(f.x() - way * f.z(), f.y(), f.z()).unit())
                .toList(), straight.corners());
    }

    private TrailerPiece plate(final LevelPlate plate) {
        final double thick = frame.thick().of(plate.kind());
        final double low = plate.over() ? plate.level() : plate.level() - thick;
        return new TrailerPiece(plate.name(), plate.kind(), true, new Slabs().up(plate.corners().stream()
                .map(c -> new Spot(c.out(), c.along())).toList(), List.of(), low, low + thick));
    }

    private double thick() {
        return frame.thick().of(new FrameParts.ChannelCrossmember());
    }
}
