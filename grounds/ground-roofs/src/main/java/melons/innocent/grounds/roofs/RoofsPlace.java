package melons.innocent.grounds.roofs;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Meshed;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.towers.walk.TowersPlace;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The towers and what is installed on their roofs, on the card: the towers drawn as towers are, by their own place, and
 * each fixture by its own mesh where the scene says it stands. Neither drawing knows of the other.
 */
final class RoofsPlace implements Place {

    private record Drawn(String name, Whole whole, Copies copies) {
    }

    private final Supplier<Scene> scene;
    private final Laid laid;
    private final List<Drawn> fixtures = new ArrayList<>();
    private TowersPlace towers;
    private Looks looks;

    RoofsPlace(final Card card, final Laid laid, final Roofs roofs, final Supplier<Scene> scene,
               final Optional<Engines> walking) {
        this.scene = scene;
        this.laid = laid;
        try {
            towers = new TowersPlace(card, laid, roofs.towers(), scene, walking);
            looks = new Looks(card, laid);
            final Meshed meshed = new Meshed(looks, new Surfaced());
            for (final melons.innocent.grounds.walk.Laid.Stood one : roofs.fixtures().stood()) {
                fixtures.add(new Drawn(one.existence().id().address(), new Whole(card, laid, meshed.pieces(
                        roofs.fixtures().faces(one))), card.copies(laid, 1)));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public String said() {
        return towers.said() + "\ninstalled: " + String.join(", ", fixtures.stream().map(one -> one.name() + " on "
                + scene.get().thing(one.name()).attached().parent().map(Path::toString).orElse("nothing")).toList());
    }

    @Override
    public List<com.example.fxsuite.vulkan.shade.Lamp> lights() {
        return towers.lights();
    }

    @Override
    public List<Dial> dials() {
        return towers.dials();
    }

    @Override
    public void readied(final Camera camera) {
        towers.readied(camera);
        final Scene now = scene.get();
        fixtures.forEach(one -> one.copies().filled(List.of(new Filling(laid.copy()).with("copied", new Standing(
                now.frame(new Path(one.name()))).matrix().columns()))));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        towers.drawn(pass, camera);
        fixtures.forEach(one -> one.whole().drawn(pass, camera, one.copies()));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        towers.seenThrough(pass, camera);
        fixtures.forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        towers.laidOver(pass, camera);
    }

    @Override
    public void close() {
        fixtures.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        fixtures.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
        if (towers != null) {
            towers.close();
            towers = null;
        }
    }
}
