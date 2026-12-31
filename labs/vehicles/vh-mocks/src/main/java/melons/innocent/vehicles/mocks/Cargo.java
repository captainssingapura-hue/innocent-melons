package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;

/**
 * What a helicopter can be given to carry under it. Each about its own middle, in the slings it is carried by, which
 * come together over it.
 */
public enum Cargo {
    /** Boards on a pallet. */
    CRATE("a crate, half a ton", 500, new Spot(1.2, 1.1, 1.4)),
    /** Water, in a frame. */
    TANK("a tank of water, a ton and a half", 1_500, new Spot(1.4, 1.3, 1.6)),
    /** The usual one of twenty feet, with little in it. */
    CONTAINER("a container, three tons", 3_000, new Spot(2.44, 2.59, 6.06)),
    /** The same, with much. */
    FULL_CONTAINER("a full container, nine tons", 9_000, new Spot(2.44, 2.59, 6.06));

    private static final double CM = 100;

    private final String title;
    private final double mass;
    private final Spot size;

    Cargo(final String title, final double mass, final Spot size) {
        this.title = title;
        this.mass = mass;
        this.size = size;
    }

    /** What it is, in words. */
    public String title() {
        return title;
    }

    /** How heavy it is, in kilograms. */
    public double mass() {
        return mass;
    }

    /** How large it is, across, up and along, in metres. */
    public Spot size() {
        return size;
    }

    /** All it is made of, in centimetres from its middle; its slings come together so far over that, in metres. */
    public List<Shape> shapes(final double ring) {
        final Shapes to = new Shapes();
        final Vec3 half = new Vec3(size.across(), size.up(), size.along()).times(CM / 2);
        switch (this) {
            case CRATE -> boards(half, to);
            case TANK -> tank(half, to);
            case CONTAINER, FULL_CONTAINER -> container(half, to);
        }
        final Forms forms = new Forms();
        final Vec3 over = new Vec3(0, ring * CM, 0);
        final List<Mesh> slings = new ArrayList<>();
        for (final int across : new int[] {-1, 1}) {
            for (final int along : new int[] {-1, 1}) {
                slings.add(forms.bar(new Vec3(across * half.x(), half.y(), along * half.z()), over, 4));
            }
        }
        to.put(Shape.Sort.UNDER, "slings", slings);
        return to.all();
    }

    private void boards(final Vec3 half, final Shapes to) {
        to.box(Shape.Sort.LOAD, "boards", new Vec3(4 - half.x(), 14 - half.y(), 4 - half.z()), new Vec3(half.x() - 4,
                half.y() - 3, half.z() - 4));
        to.box(Shape.Sort.SEAT, "pallet", half.times(-1), new Vec3(half.x(), 14 - half.y(), half.z()));
        edges(half, 8, Shape.Sort.SEAT, to);
    }

    private void tank(final Vec3 half, final Shapes to) {
        to.box(Shape.Sort.METAL, "tank", new Vec3(9 - half.x(), 12 - half.y(), 9 - half.z()), new Vec3(half.x() - 9,
                half.y() - 9, half.z() - 9));
        edges(half, 7, Shape.Sort.UNDER, to);
    }

    private void container(final Vec3 half, final Shapes to) {
        to.box(Shape.Sort.HITCH, "walls", new Vec3(5 - half.x(), 14 - half.y(), 5 - half.z()), new Vec3(half.x() - 5,
                half.y() - 5, half.z() - 5));
        final Forms forms = new Forms();
        final List<Mesh> ribs = new ArrayList<>();
        final int many = 12;
        for (final int side : new int[] {-1, 1}) {
            for (int k = 1; k < many; k++) {
                final double at = half.z() * (2.0 * k / many - 1);
                ribs.add(forms.bar(new Vec3(side * (half.x() - 5), 14 - half.y(), at), new Vec3(side * (half.x() - 5),
                        half.y() - 8, at), 5, 18));
            }
        }
        to.put(Shape.Sort.HITCH, "ribs", ribs);
        edges(half, 14, Shape.Sort.HITCH, to);
    }

    /** A bar so thick along each of its edges. */
    private void edges(final Vec3 half, final double thick, final Shape.Sort sort, final Shapes to) {
        final Forms forms = new Forms();
        final Vec3 in = half.minus(new Vec3(thick / 2, thick / 2, thick / 2));
        final List<Mesh> all = new ArrayList<>();
        for (final int one : new int[] {-1, 1}) {
            for (final int other : new int[] {-1, 1}) {
                all.add(forms.bar(new Vec3(-half.x(), one * in.y(), other * in.z()), new Vec3(half.x(), one * in.y(),
                        other * in.z()), thick));
                all.add(forms.bar(new Vec3(one * in.x(), -half.y(), other * in.z()), new Vec3(one * in.x(), half.y(),
                        other * in.z()), thick));
                all.add(forms.bar(new Vec3(one * in.x(), other * in.y(), -half.z()), new Vec3(one * in.x(), other * in
                        .y(), half.z()), thick));
            }
        }
        to.put(sort, "edges", all);
    }

    /** What it hangs by, as many pieces as {@code many}, each a metre high about its middle, to be made as long as it
     * is. */
    public List<Shape> rope(final int many) {
        final Shapes to = new Shapes();
        for (int k = 0; k < many; k++) {
            to.put(Shape.Sort.UNDER, "rope " + k, new Forms().bar(new Vec3(0, -CM / 2, 0), new Vec3(0, CM / 2, 0), 6));
        }
        return to.all();
    }
}
