package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Optional;

/**
 * The lit eye bar a Life robot has on its head: its pieces of the visor's paint on the head, in the body's frame as
 * it is bound. A lit piece elsewhere, as the framed robot's core on its chest, is no part of it.
 *
 * @param avatar the robot
 */
public record EyeBar(Avatar avatar) {

    /** The middle of the bar's front: across and up its middle, ahead its furthest; none, where it has no bar. */
    public Optional<Vec3> middle() {
        final double[] least = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        final double[] most = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (final Avatar.Piece piece : avatar.pieces()) {
            if (piece.part() == Part.HEAD && piece.paint() == Paint.VISOR) {
                for (final Vec3 at : piece.mesh().points()) {
                    least[0] = Math.min(least[0], at.x());
                    least[1] = Math.min(least[1], at.y());
                    least[2] = Math.min(least[2], at.z());
                    most[0] = Math.max(most[0], at.x());
                    most[1] = Math.max(most[1], at.y());
                    most[2] = Math.max(most[2], at.z());
                }
            }
        }
        return least[0] > most[0] ? Optional.empty()
                : Optional.of(new Vec3((least[0] + most[0]) / 2, (least[1] + most[1]) / 2, most[2]));
    }
}
