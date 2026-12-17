package melons.innocent.core.moving;

import melons.innocent.core.motion.Carried;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;

import java.util.Optional;

/**
 * The one place where whoever goes about is put in a scene, attached to what bears them; and asked how they were
 * carried since.
 */
public record Riders() {

    /**
     * {@code scene} with the one called {@code name} standing so in the world, borne by what is at {@code on}; or by
     * nothing, in the air or on the open ground. It is made or made anew where {@code body} is another than it was.
     */
    public Scene stood(final Scene scene, final String name, final Body body, final Frame stands,
                       final Optional<Path> on) {
        final Changes changes = scene.changes();
        if (scene.things().containsKey(name) && !scene.thing(name).umbrella().equals(body)) {
            changes.gone(name);
        }
        if (!scene.things().containsKey(name) || !scene.thing(name).umbrella().equals(body)) {
            changes.rooted(name, body, stands);
        }
        on.ifPresentOrElse(path -> changes.on(name, path), () -> changes.off(name));
        return changes.moved(name, on.map(path -> scene.frame(path).within(stands)).orElse(stands)).scene();
    }

    /** How the one called {@code name} was carried from {@code before} to {@code now}; nothing, where it was not. */
    public Optional<Carried> carried(final Scene before, final Scene now, final String name) {
        if (before == now || !now.things().containsKey(name) || !before.things().containsKey(name)) {
            return Optional.empty();
        }
        final Frame was = before.frame(new Path(name));
        final Frame is = now.frame(new Path(name));
        return was.equals(is) ? Optional.empty()
                : Optional.of(new Carried(was.at(), is.at(), was.turned().back().then(is.turned())));
    }
}
