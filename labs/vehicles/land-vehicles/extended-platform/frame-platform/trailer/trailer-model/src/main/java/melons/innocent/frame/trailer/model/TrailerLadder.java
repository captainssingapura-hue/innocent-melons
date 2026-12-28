package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.MadeLadder;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A container trailer's frame as its parts and how they are joined, nearly all of it welded: put together from the
 * plate its pin is in, the pin's middle at nought along; the legs it stands on in front, the guard and the lamps
 * behind; and the frame its axles hang in slid under it.
 *
 * @param frame its figures
 */
public record TrailerLadder(ContainerTrailerFrame frame) implements MadeLadder {

    /** What the place is called on its plate, its root, that lies on a fifth wheel, the pin through its middle. */
    public static final String DRAWN = "fifth wheel";
    /** What the frame is called. */
    public static final String NAME = "The container trailer's frame, so far";

    /** Every piece of it, where it stands. */
    List<TrailerPiece> pieces() {
        final List<TrailerPiece> all = new ArrayList<>(new TrailerCoupler(frame).pieces());
        all.addAll(new TrailerBeams(frame).pieces());
        all.addAll(new TrailerBars(frame).pieces());
        all.addAll(new TrailerBolsters(frame).pieces());
        all.addAll(new TrailerLegBrackets(frame).pieces());
        all.addAll(new TrailerLegs(frame).pieces());
        all.addAll(new TrailerGuard(frame).pieces());
        all.addAll(new TrailerLamps(frame).pieces());
        all.addAll(new TrailerSlide(frame).pieces());
        return all;
    }

    /** What those of its pieces are called that stay where they are when its axles are slid. */
    public List<String> still() {
        final List<TrailerPiece> all = pieces();
        return all.subList(0, all.size() - new TrailerSlide(frame).pieces().size()).stream().map(TrailerPiece::name)
                .toList();
    }

    /** Its parts, joined. */
    public Platform platform() {
        final List<TrailerWeld> welds = new TrailerWelds(frame).all();
        final Map<String, TrailerPiece> pieces = new LinkedHashMap<>();
        pieces().forEach(piece -> pieces.put(piece.name(), piece));
        final Map<String, Part> parts = new LinkedHashMap<>();
        pieces.forEach((name, piece) -> parts.put(name, piece.part(points(piece, pieces, welds),
                name.equals(TrailerCoupler.PLATE))));
        return new Platform(NAME, parts.get(TrailerCoupler.PLATE), welds.stream().map(weld -> new Connection(
                weld.carried() + " on the " + weld.carrier(), parts.get(weld.carrier()),
                point(pieces.get(weld.carrier()), pieces.get(weld.carried())), parts.get(weld.carried()),
                point(pieces.get(weld.carried()), pieces.get(weld.carrier())), weld.by())).toList());
    }

    /** It put together: the ground at nought, and its pin at nought along. */
    @Override
    public Assembled assembled() {
        return new Assembly(platform()).assembled();
    }

    @Override
    public TrailerLadder thickened(final Leaf<?> part, final double centimetres) {
        return new TrailerLadder(frame.thickened(part, centimetres));
    }

    /** Where {@code piece} is joined to others, each place called what is joined there. */
    private Map<String, Vec3> points(final TrailerPiece piece, final Map<String, TrailerPiece> pieces,
                                     final List<TrailerWeld> welds) {
        final Map<String, Vec3> points = new LinkedHashMap<>();
        welds.stream().filter(weld -> weld.joins(piece.name())).forEach(weld -> {
            final String other = weld.other(piece.name());
            points.put(point(piece, pieces.get(other)), weld.at());
            if (!piece.paired() && pieces.get(other).paired()) {
                points.put(other + ", left", new Vec3(-weld.at().x(), weld.at().y(), weld.at().z()));
            }
        });
        points.putAll(piece.open());
        return points;
    }

    /** What the place is called where {@code other} is joined to {@code piece}. */
    private String point(final TrailerPiece piece, final TrailerPiece other) {
        return other.name() + (!piece.paired() && other.paired() ? ", right" : "");
    }
}
