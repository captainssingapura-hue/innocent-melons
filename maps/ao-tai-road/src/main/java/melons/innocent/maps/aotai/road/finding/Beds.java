package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.roads.finding.Chain;
import melons.innocent.grounds.roads.finding.Divided;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Proposed;
import melons.innocent.grounds.works.under.ProposedBox;
import melons.innocent.grounds.works.under.ProposedBridge;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.Way;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Finds the groundworks for a section of the ridge's road on the ridge, or for all of them, and writes each section's
 * down one after another, in a file of its own in the directory that is told.
 */
public final class Beds {

    private static final String SAID = "Found on the land by Beds, and kept. Its surface is had from the road.";
    /** How much of a section beside a ramp is the ramp's, in metres: past the other carriageway's turns. */
    static final int RAMPS = 50;
    /** How near to each other a section and a ramp it comes to are, in centimetres: as a road for both ways is wide. */
    private static final double NEAR = 1_500;
    /** A round tunnel: how wide from its middle, how high that is, how thick its concrete, and its box's roof. */
    private static final double WIDE = 5;
    private static final double MIDDLE = 2.5;
    private static final double LINING = 0.5;
    private static final double MOUTH = 5.7;

    /** Every road there is, which the groundwork of each is to keep off. */
    private final MapWorks roads = new MapWorks(new RidgeRoads().map());

    public static void main(final String[] args) throws IOException {
        final Base ridge = new AoTai().chart().base();
        final Beds beds = new Beds();
        for (final Section section : beds.sections()) {
            final List<Divided.Piece> pieces = beds.divided(ridge, section).pieces();
            // each by itself, and written in order
            final List<String> texts = pieces.parallelStream().map(piece -> new SupportingText().text(beds
                    .under(ridge, piece), SAID)).toList();
            Files.writeString(Path.of(args[0], new RidgeGroundworks().file(section.name())), String.join("\n", texts));
        }
    }

    /** Every section that goes along, but those that are the ramps' own: plain ones, and forks. */
    List<Section> sections() {
        return new RidgeRoads().map().sections().stream().map(Owned::section).filter(section -> section instanceof
                PlainSection || section instanceof ForkSection).filter(section -> !ramp(section)).toList();
    }

    private Stream<PlainSection> plain() {
        return new RidgeRoads().map().sections().stream().map(Owned::section).filter(PlainSection.class::isInstance)
                .map(PlainSection.class::cast);
    }

    private boolean ramp(final Section section) {
        return section.name().contains(" round ramp ");
    }

    /** A section divided by what is to be under it. */
    Divided divided(final Base ridge, final Section section) {
        final List<PlainSection> ramps = plain().filter(this::ramp).toList();
        final End from = section.works().in(Way.MAIN);
        final End to = section.works().out(Way.MAIN);
        final int begins = ramps.stream().anyMatch(ramp -> by(ramp, from)) ? RAMPS : 0;
        final int ends = ramps.stream().anyMatch(ramp -> by(ramp, to)) ? RAMPS : 0;
        return new Divided(new Chain(List.of(section)), begins, ends, ridge.natural(), ridge.called().datum(),
                new RoadsUnder(roads, section.name()));
    }

    /** Whether an end of a carriageway is at either end of a ramp: a road for both ways is told one way alone. */
    private boolean by(final PlainSection ramp, final End end) {
        return near(ramp.works().in(Way.MAIN), end) || near(ramp.works().out(Way.MAIN), end);
    }

    private boolean near(final End one, final End other) {
        return Math.hypot(one.at().x() - other.at().x(), one.at().z() - other.at().z()) < NEAR;
    }

    /** What is found for a piece of one. */
    Supporting under(final Base ridge, final Divided.Piece piece) {
        return switch (piece.under()) {
            case BRIDGE -> bridged(ridge, piece.parts().getFirst());
            case BOX -> boxed(ridge, piece.parts().getFirst(), piece.behind());
            case EARTHWORK -> found(ridge, piece.parts().getFirst());
            case ROUND -> rounded(piece.parts().getFirst());
        };
    }

    /** A round tunnel is as any other is: room for the road and a lorry on it, and the land has no say in that. */
    RoundTunnel rounded(final Part part) {
        return new RoundTunnel(part.name() + ": round tunnel", List.of(part), WIDE, MIDDLE, LINING, LINING,
                new RoundTunnel.Mouth(MOUTH, LINING));
    }

    Earthwork found(final Base ridge, final Part part) {
        final String name = part.name() + ": earthwork";
        return new Proposed(name, List.of(part), undersides(ridge, part), ridge.natural(), ridge.called().datum(),
                new RoadsUnder(roads, part.of())).found();
    }

    Bridge bridged(final Base ridge, final Part part) {
        return new ProposedBridge(part.name() + ": bridge", List.of(part), undersides(ridge, part), ridge.natural(),
                ridge.called().datum(), new RoadsUnder(roads, part.of())).found();
    }

    BoxTunnel boxed(final Base ridge, final Part part, final BoxTunnel.Behind behind) {
        return new ProposedBox(part.name() + ": box tunnel", List.of(part), behind, undersides(ridge, part), ridge
                .natural(), ridge.called().datum()).found();
    }

    /** The underside of that part, whatever it is to lie on: nothing is said of that yet. */
    private List<Strip> undersides(final Base ridge, final Part part) {
        final Sides.Side any = new Sides.Side(1, 1);
        final Sides sides = new Sides(List.of(new Sides.At(0, any, any)));
        return new RidgeGroundworks().laid(new Earthwork("any", List.of(part), Optional.empty(), sides, sides, 1), ridge
                .called().datum()).undersides();
    }
}
