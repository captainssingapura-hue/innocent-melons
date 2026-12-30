package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.Tone;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Drum;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The walks' bot riding, in a mock's plain colours for its own metals.
 *
 * @param seat where it sits, under its hips
 * @param how  how it sits there
 * @param who  which it is
 * @param called what its parts are called by
 */
record Rider(Vec3 seat, Astride how, Bot who, String called) {

    /** As large as it walks. */
    Rider(final Vec3 seat, final Astride how) {
        this(seat, how, new Bot(), "rider's");
    }

    void drawn(final Shapes to) {
        final Mesh box = new Cuboid(1, 1, 1).formed();
        final Mesh drum = new Drum().formed();
        final Forms forms = new Forms();
        final Map<Shape.Sort, List<Mesh>> of = new EnumMap<>(Shape.Sort.class);
        final List<Courier.Placed> whole = who.astride(how);
        final List<Courier.Placed> body = who.headless(whole);
        for (final Courier.Placed part : whole) {
            of.computeIfAbsent(body.contains(part) ? sort(part.tone()) : head(part.tone()), sort -> new
                    ArrayList<>()).add(forms.moved(new Merged(List.of( new Merged.Placed(part.round() ? drum : box,
                            part.stands()))).mesh(), seat));
        }
        of.forEach((sort, meshes) -> to.put(sort, name(sort), meshes));
    }

    private String name(final Shape.Sort sort) {
        return switch (sort) {
            case RIDER -> called + " body";
            case HEAD -> called + " head";
            case EYES -> called + " eyes";
            case LIMB -> called + " limbs";
            default -> called + " joints";
        };
    }

    private Shape.Sort head(final Tone tone) {
        return tone == Tone.VISOR ? Shape.Sort.EYES : Shape.Sort.HEAD;
    }

    private Shape.Sort sort(final Tone tone) {
        return switch (tone) {
            case GOLD -> Shape.Sort.RIDER;
            case TITANIUM -> Shape.Sort.LIMB;
            default -> Shape.Sort.UNDER;
        };
    }
}
