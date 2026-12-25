package melons.innocent.extended.exhaust;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * How big a box that cleans burnt gas is. In centimetres.
 *
 * @param half   half of how long it is
 * @param wide   how wide it is
 * @param high   how high
 * @param square how square its section is, 2 round
 * @param wall   how thick its casing is, its skins together
 * @param cover  each end's cover: how long, and how far out over the rest
 * @param ears   what it hangs by, a plate on each end: how wide and high
 * @param eared  how far over the box's middle the ears' own is
 * @param in     where its gas comes in: from the face the pipe there meets, by its corners to inside it, from its
 *               middle
 * @param out    where that goes out: from inside it to such a face, likewise
 */
public record CleanerSize(double half, double wide, double high, double square, double wall, Spot cover, Spot ears,
                          double eared, List<Vec3> in, List<Vec3> out) {

    public CleanerSize {
        in = List.copyOf(in);
        out = List.copyOf(out);
        if (cover.u() * 2 >= 2 * half) {
            throw new IllegalArgumentException("covers no longer than the box: " + cover);
        }
    }
}
