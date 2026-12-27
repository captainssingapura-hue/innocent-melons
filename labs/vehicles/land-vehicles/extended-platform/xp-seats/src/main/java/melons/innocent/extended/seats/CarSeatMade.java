package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;

import java.util.List;

/**
 * A car's front seat as pieces, the right one: two tracks, a pan of sheet that slides on them, a back's frame that
 * turns on the pan ({@link ReclinerMade}), a cushion of foam on either, and a head rest on two posts
 * ({@link HeadRestMade}).
 *
 * @param name  what it is called, as every piece's name begins
 * @param lines its figures
 * @param walls how thick its sheet is
 */
public record CarSeatMade(String name, CarSeatLines lines, SeatWalls walls) {

    /** What its tracks' places are called that it is bolted down at. */
    public static final String BACK = "floor, back";
    public static final String FRONT = "floor, front";
    /** How far the pan goes on behind the cushion. */
    static final double BEHIND = 6;
    /** How far off its frame's foot the back cushion begins. */
    private static final double FOOT = 1.2;

    /** Its pieces. */
    public List<Piece> pieces() {
        final SeatForms forms = new SeatForms(seat(), walls);
        final ReclinerMade recliner = recliner();
        final HeadRestMade rest = rest();
        return List.of(
                steel(" tracks", new SeatParts.SeatTrack(), forms.tracks(lines.track(), lines.room().top(),
                        lines.back(), lines.front())),
                steel(" pan", new SeatParts.SeatPan(), recliner.pan(forms.pan(recliner.half(), BEHIND,
                        lines.track()))),
                steel(" recliner", new SeatParts.BackRecliner(), recliner.mesh()),
                steel(" back frame", new SeatParts.SeatBackFrame(), rest.sockets(forms.frame(recliner.side(),
                        List.of(recliner.hole())))),
                foam(" cushion", new SeatParts.SeatCushion(), forms.cushion()),
                foam(" back cushion", new SeatParts.BackCushion(), forms.back(FOOT,
                        seat().back().wide() / 2 - 0.6)),
                steel(" head rest posts", new SeatParts.HeadRestPosts(), rest.posts()),
                foam(" head rest", new SeatParts.HeadRest(), rest.pad()));
    }

    /** How they are joined. */
    public List<Joint> joints() {
        final SeatLines seat = seat();
        final SeatLines.Track track = lines.track();
        return List.of(
                joint(" tracks", " pan", seat.sat().minus(new Vec3(-track.half(), track.under(), 0)),
                        Joining.SLIDING),
                joint(" pan", " cushion", seat.cushioned(seat.cushion().length() / 2, 0), Joining.SEATED),
                joint(" pan", " recliner", recliner().bolted(), Joining.BOLTED),
                joint(" recliner", " back frame", recliner().turned(), Joining.HINGE),
                joint(" back frame", " back cushion", seat.leant(seat.back().high() / 2, 0), Joining.SEATED),
                joint(" back frame", " head rest posts", rest().socket(), Joining.SLIDING),
                joint(" head rest posts", " head rest", rest().bonded(), Joining.BONDED));
    }

    /** Where its tracks are bolted down, the outer one's places: behind, and ahead. */
    public List<Pieced.Held> held() {
        return List.of(new Pieced.Held(tracks(), BACK, bolt(lines.room().back())),
                new Pieced.Held(tracks(), FRONT, bolt(lines.room().front())));
    }

    /** What its tracks are called, that all else of it is on. */
    public String tracks() {
        return name + " tracks";
    }

    private Vec3 bolt(final double along) {
        return new Vec3(seat().hip().x() + lines.track().half(), lines.room().top(), along);
    }

    private ReclinerMade recliner() {
        return new ReclinerMade(seat(), lines.turn(), walls);
    }

    private HeadRestMade rest() {
        return new HeadRestMade(seat(), lines.rest());
    }

    private SeatLines seat() {
        return lines.seat();
    }

    private Joint joint(final String carrier, final String carried, final Vec3 at, final Joining joining) {
        return new Joint(name + carrier, name + carried, at, joining);
    }

    private Piece steel(final String what, final Leaf<?> kind, final Mesh form) {
        return new Piece(name + what, Group.SEATS, kind, true, Material.STEEL, form);
    }

    private Piece foam(final String what, final Leaf<?> kind, final Mesh form) {
        return new Piece(name + what, Group.SEATS, kind, true, Material.FOAM, form);
    }
}
