package melons.innocent.demos.aotai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.existence.Figures;
import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * An emblem on a back made for the trial: on a flat shell with a spine standing proud down its middle, it is worn to
 * the side of the spine, flat on the shell, as far off it as it is told and no further, cutting into nothing; on a
 * back that curves like a drum, it is not worn at all, since it would stand off the shell at its edges.
 */
class EmblemTest {

    private static final Vec3 OUT = new Vec3(0, 0, -1);

    @Test
    void onAFlatBackItSitsBesideTheSpineAsFarOffAsItIsTold() {
        final Optional<Emblem.Sits> sits = new Emblem("M", 7, 0.3, 1.2).on(robot(List.of(plate(Paint.SHELL, -15, 15,
                -11), plate(Paint.FRAME, -1, 1, -11.5))));
        assertTrue(sits.isPresent(), "worn");
        assertTrue(sits.get().across() - 3.5 > 1, "beside the spine: " + sits.get().across());
        assertEquals(0.3, sits.get().least(), 1e-9, "as near as told");
        assertEquals(0.3, sits.get().most(), 1e-6, "and no further, the shell being flat");
        assertTrue(sits.get().sheet().points().stream().allMatch(p -> p.z() < -11), "out from the shell");
    }

    @Test
    void onABackThatCurvesLikeADrumItIsNotWorn() {
        final List<Avatar.Piece> drum = new ArrayList<>();
        final double radius = 6;
        for (int k = 0; k < 24; k++) {
            final double a = Math.PI * k / 24;
            final double b = Math.PI * (k + 1) / 24;
            drum.add(new Avatar.Piece(Part.ABDOMEN, Paint.SHELL, quad(new Vec3(radius * Math.cos(a), 10,
                    -radius * Math.sin(a)), new Vec3(radius * Math.cos(b), 10, -radius * Math.sin(b)), new Vec3(radius
                            * Math.cos(b), 30, -radius * Math.sin(b)), new Vec3(radius * Math.cos(a), 30, -radius * Math
                                    .sin(a)))));
        }
        assertTrue(new Emblem("M", 7, 0.3, 1.2).on(robot(drum)).isEmpty(), "not worn where it would float");
    }

    /** A shelled robot whose abdomen is {@code pieces} and nothing else. */
    private Avatar robot(final List<Avatar.Piece> pieces) {
        return new Avatar(new Figures.ShelledRobot(), new Rig(Proportions.MODEL, Pose.REST, false), pieces);
    }

    /** A flat plate of the abdomen, of {@code paint}, from {@code left} to {@code right} across, {@code z} back. */
    private Avatar.Piece plate(final Paint paint, final double left, final double right, final double z) {
        return new Avatar.Piece(Part.ABDOMEN, paint, quad(new Vec3(left, 10, z), new Vec3(right, 10, z), new Vec3(
                right, 30, z), new Vec3(left, 30, z)));
    }

    private Mesh quad(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        return new Mesh(List.of(a, b, c, d), List.of(OUT, OUT, OUT, OUT), List.of(0, 1, 2, 0, 2, 3));
    }
}
