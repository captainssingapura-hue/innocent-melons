package melons.innocent.demos.minimap;

import com.example.fxsuite.texture.lab.CarBody;
import com.example.fxsuite.texture.lab.CarFaces;
import com.example.fxsuite.texture.lab.CarWheels;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.works.Besides;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * A few cars left standing: each the material lab's plain car body, in a paint of its own, met as two boxes, its body
 * and its cabin. Nobody drives them.
 */
record ParkedCars(List<Car> cars) implements Besides {

    /** What a car may be painted. */
    enum Paint {
        RED(0.50, 0.06, 0.05), WHITE(0.86, 0.87, 0.86), GREY(0.30, 0.33, 0.37);

        private final double red;
        private final double green;
        private final double blue;

        Paint(final double red, final double green, final double blue) {
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        Vec3 colour() {
            return new Vec3(red, green, blue);
        }
    }

    /** One of them: its name in the scene, where it stands, its nose to its frame's left, and its paint. */
    record Car(String name, Frame stands, Paint paint) {
    }

    ParkedCars {
        cars = List.copyOf(cars);
    }

    private Umbrella thing() {
        final Umbrella body = new Plain(new Bounds(new Spot(-227, 0, -85), new Spot(227, 90, 85)));
        final Umbrella cabin = new Plain(new Bounds(new Spot(-98, 90, -75), new Spot(140, 140, 75)));
        return new Made(Map.of("body", new Umbrella.Fitted(new Frame(), body), "cabin", new Umbrella.Fitted(new Frame(),
                cabin)));
    }

    @Override
    public Changes into(final Changes changes) {
        Changes now = changes;
        for (final Car car : cars) {
            now = now.rooted(car.name(), thing(), car.stands());
        }
        return now;
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        try {
            return new CarsDrawn(card, laid, around, cars, new CarFaces(new CarBody().skeleton()), new CarWheels(
                    new CarBody()));
        } catch (final RuntimeException refused) {
            around.close();
            throw refused;
        }
    }
}
