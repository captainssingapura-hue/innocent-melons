package melons.innocent.figures.walked;

import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.life.body.vulkan.lineup.AvatarMaker;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

/**
 * One of the Life unit's robots, by name: shelled or framed, made as its avatar bench makes it, or taken from the
 * shelf where it is baked, which is a moment's work; a first bake on an empty shelf takes minutes.
 *
 * @param kind which robot: shelled or framed
 */
public record Made(String kind) {

    /** The robot, made or taken from the shelf. */
    public Avatar avatar() {
        final String asked = kind.trim().toLowerCase(Locale.ROOT) + "-robot";
        final AtomicReference<Avatar> found = new AtomicReference<>();
        new AvatarMaker().made(step -> { }, avatar -> {
            if (avatar.kind().name().equals(asked)) {
                found.set(avatar);
            }
        });
        if (found.get() == null) {
            throw new IllegalArgumentException("the Life unit makes no robot called " + asked);
        }
        return found.get();
    }
}
