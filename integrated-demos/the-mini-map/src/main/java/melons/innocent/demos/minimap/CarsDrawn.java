package melons.innocent.demos.minimap;

import com.example.fxsuite.texture.lab.CarFaces;
import com.example.fxsuite.texture.lab.CarWheels;
import com.example.fxsuite.texture.lab.Sheeted;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.works.Within;
import melons.innocent.towers.walk.StoodAt;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Parked cars on the card, in a place: each of one form and painted its own colour, so a mesh of its own. */
final class CarsDrawn extends Within {

    private record Drawn(Whole whole, Copies copies) {
    }

    private final List<Drawn> all = new ArrayList<>();
    private final Looks looks;
    private final Surfaced surfaces = new Surfaced();

    CarsDrawn(final Card card, final Laid laid, final Place around, final List<ParkedCars.Car> cars,
              final CarFaces faces, final CarWheels wheels) {
        super(around);
        looks = new Looks(card, laid);
        try {
            final Mesh lining = new Sheeted(faces.body()).lining(Stream.concat(faces.inside(wheels.within()).stream(),
                    wheels.wells().stream()).toList());
            final Vec3 white = new Vec3(1, 1, 1);
            for (final ParkedCars.Car car : cars) {
                final List<Whole.Piece> pieces = List.of(
                        piece(new Materials.MetallicPaint(), car.paint().colour(), new Sheeted(faces.body()).formed()),
                        piece(new Materials.Rubber(), white, lining),
                        piece(new Materials.Rubber(), white, new Sheeted(wheels.tyres()).formed()),
                        piece(new Materials.Steel(), white, new Sheeted(wheels.discs()).formed()),
                        piece(new Materials.Glass(), white, new Sheeted(faces.glass()).formed()));
                all.add(new Drawn(new Whole(card, laid, pieces), card.copies(laid, 1).filled(List.of(laid.copied(
                        new StoodAt(car.stands()).matrix())))));
            }
        } catch (final RuntimeException refused) {
            gone();
            throw refused;
        }
    }

    private Whole.Piece piece(final Material material, final Vec3 tint, final Mesh mesh) {
        return new Whole.Piece(looks.of(surfaces.of(material)), tint, mesh, new Mat4());
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        super.drawn(pass, camera);
        all.forEach(one -> one.whole().drawn(pass, camera, one.copies()));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        super.seenThrough(pass, camera);
        all.forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    private void gone() {
        all.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        all.clear();
        looks.close();
    }

    @Override
    public void close() {
        gone();
        super.close();
    }
}
