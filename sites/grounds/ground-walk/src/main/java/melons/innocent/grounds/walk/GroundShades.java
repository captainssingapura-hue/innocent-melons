package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Tint;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;

import java.util.ArrayList;
import java.util.List;

/**
 * What colour each ground has far off, as its own surface has it: the mean of it, and how unevenly light and dark it
 * is from place to place, as a wood is by its crowns and a meadow hardly. A point of a picture of the land is a mix of
 * the grounds of it and the eight about it, so one goes over into the next; and is as much lighter or darker, by
 * chance of its own, as its ground is uneven, so that a wood keeps its grain and is the same on the whole. A wood whose
 * trees are known has their colours in place of its ground's ({@link WoodShades}).
 */
final class GroundShades {

    /** At how many places a ground's colour is asked, and what a pixel covers for how uneven it is, centimetres. */
    private static final int PLACES = 256;
    private static final double CLOSE = 200;
    /** How wide a point may be and still be as uneven as that; a wider one evens out, having more of it in it. */
    private static final double EVENED = 800;
    /** How far even chance reaches for a mean difference of one: the square root of three. */
    private static final double EVENLY = Math.sqrt(3);
    private static final int BYTE = 0xff;
    /** How much of a mix a point is each way, itself and one on each side. */
    private static final int[] WEIGHS = {1, 2, 1};
    private static final double WEIGHT = 16;
    /**
     * A wood whose floor is under snow, and one with litter on it, which are none of the grounds: each is seen as its
     * trees with that between them.
     */
    private static final int SNOWED_WOOD = Ground.values().length;
    private static final int LITTERED_WOOD = SNOWED_WOOD + 1;

    /** A ground's colour, and how much its brightness is off its mean on the whole, of that mean. */
    private record Shade(Vec3 colour, double uneven) {
    }

    private final double step;
    private final List<Shade> shades = new ArrayList<>();
    private final Vec3 floor;

    /** Each ground's, for a picture whose points are {@code step} centimetres apart. */
    GroundShades(final double step) {
        this.step = step;
        for (final Ground ground : Ground.values()) {
            shades.add(ground == Ground.NOTHING ? new Shade(new Vec3(0, 0, 0), 0) : shade(ground.cover()));
        }
        this.floor = shade(Ground.FOREST.floor()).colour();
    }

    /** What a point of a picture is of that is {@code ground}, {@code beneath} lying under the trees of a wood. */
    byte code(final Ground ground, final Ground beneath) {
        return (byte) (ground != Ground.FOREST || beneath == Ground.FOREST ? ground.ordinal() : beneath == Ground.SNOW
                ? SNOWED_WOOD : LITTERED_WOOD);
    }

    /** What lies under the trees of a point so coded: a wood's own floor, unless it is a wood with snow or litter. */
    Ground beneath(final byte code) {
        return code == SNOWED_WOOD ? Ground.SNOW : code == LITTERED_WOOD ? Ground.LITTER : Ground.FOREST;
    }

    private boolean wood(final int code) {
        return code >= SNOWED_WOOD || code == Ground.FOREST.ordinal();
    }

    /** One ground's colour far off, as a point of a picture has it. */
    int plain(final Ground ground) {
        return packed(shades.get(ground.ordinal()).colour(), 1);
    }

    /** The colour on the whole of what lies under a wood's trees. */
    Vec3 floor() {
        return floor;
    }

    /** The colour of a ground on the whole. */
    Vec3 colour(final Ground ground) {
        return shades.get(ground.ordinal()).colour();
    }

    /**
     * The colour of the {@code point}th of a picture so many points {@code wide}, whose {@code grounds} are known by
     * their {@link #code}s, where it is {@code at} on the land, the trees there being as {@code woods} have them.
     */
    int mixed(final byte[] grounds, final int wide, final int point, final WoodShades woods, final Spot at) {
        final Spot asked = woods.asked(at, chance(~(2L * point)), chance(~(2L * point + 1)));
        final Vec3 wood = woods.mean(asked).orElse(colour(Ground.FOREST));
        final int column = point % wide;
        final int row = point / wide;
        final int last = grounds.length / wide - 1;
        double red = 0;
        double green = 0;
        double blue = 0;
        for (int beside = 0; beside < WEIGHS.length * WEIGHS.length; beside++) {
            final int right = beside % WEIGHS.length;
            final int down = beside / WEIGHS.length;
            final int ground = grounds[Math.clamp(row + down - 1, 0, last) * wide + Math.clamp(column + right - 1, 0,
                    wide - 1)];
            final Vec3 colour = wood(ground) ? wood : shades.get(ground).colour();
            final double weighs = WEIGHS[right] * WEIGHS[down] / WEIGHT;
            red += weighs * colour.x();
            green += weighs * colour.y();
            blue += weighs * colour.z();
        }
        if (wood(grounds[point]) && woods.mean(asked).isPresent()) {
            return packed(new Vec3(red, green, blue).plus(woods.off(asked, chance(point), chance(point + (1L << 40)))),
                    1);
        }
        final int own = wood(grounds[point]) ? Ground.FOREST.ordinal() : grounds[point];
        return packed(new Vec3(red, green, blue), 1 + shades.get(own).uneven() * EVENLY * (2 * chance(point) - 1));
    }

    /** A share of one, by a whole number. */
    private double chance(final long which) {
        long mixed = (which + 1) * 0x9E3779B97F4A7C15L;
        mixed = (mixed ^ mixed >>> 32) * 0xD6E8FEB86659FD93L;
        mixed = (mixed ^ mixed >>> 32) * 0xD6E8FEB86659FD93L;
        return ((mixed ^ mixed >>> 32) >>> 11) * 0x1.0p-53;
    }

    private int packed(final Vec3 colour, final double light) {
        return BYTE << 24 | part(colour.x() * light) << 16 | part(colour.y() * light) << 8 | part(colour.z() * light);
    }

    private int part(final double of) {
        return (int) Math.clamp(Math.rint(of * BYTE), 0, BYTE);
    }

    private Shade shade(final Cover cover) {
        final Reckoning colour = new Reckoning(new Shades().of((Material) cover.material()).colour().node());
        final List<Vec3> far = places(colour, cover, step);
        final List<Double> bright = places(colour, cover, CLOSE).stream().map(one -> one.x() + one.y() + one.z())
                .toList();
        final double mean = bright.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        final double off = bright.stream().mapToDouble(one -> (one - mean) * (one - mean)).average().orElseThrow();
        return new Shade(far.stream().reduce(Vec3::plus).orElseThrow().times(1.0 / PLACES), Math.sqrt(off) / mean
                * Math.min(1, EVENED / step));
    }

    /** What the surface comes to here and there on the ground, a pixel covering so much of it. */
    private List<Vec3> places(final Reckoning colour, final Cover cover, final double covers) {
        final List<Vec3> places = new ArrayList<>();
        for (int place = 0; place < PLACES; place++) {
            final double[] there = colour.at(new Tint().given(new Seen().sample(new Vec3(3_700.0 * place, 5_300.0
                    * place, 700.0 * place), covers), cover.red(), cover.green(), cover.blue()));
            places.add(new Vec3(there[0], there[1], there[2]));
        }
        return places;
    }
}
