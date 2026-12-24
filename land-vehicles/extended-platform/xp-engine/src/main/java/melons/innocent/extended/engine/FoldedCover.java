package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A cover closed over what works an engine's valves: one section, up one side, over and down the other, carried all its
 * length and closed at its ends; what the oil is poured in by on its top, if it has one; and holes through its top, if
 * something goes down through it.
 *
 * @param section its section, across and up, from one side's foot over to the other's
 * @param first   what closes its first end: that section, or one cut out for what goes through there
 * @param front   where along the engine it begins
 * @param length  how long it is
 * @param thick   how thick it is
 * @param holed   which of its section's sides has the holes, from nought
 * @param holes   the holes: so far across that side, and so far along it
 * @param filler  what oil is poured in by, if it has one
 */
public record FoldedCover(List<Spot> section, List<Spot> first, double front, double length, double thick,
                          int holed, List<List<Spot>> holes, Optional<Filler> filler) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    public FoldedCover {
        section = List.copyOf(section);
        first = List.copyOf(first);
        holes = holes.stream().map(List::copyOf).toList();
    }

    /** One with no holes. */
    public FoldedCover(final List<Spot> section, final List<Spot> first, final double front, final double length,
                       final double thick, final Optional<Filler> filler) {
        this(section, first, front, length, thick, 0, List.of(), filler);
    }

    /**
     * What oil is poured in by, a cap on it.
     *
     * @param at     where its foot is: across, and up
     * @param along  how far along the engine it is
     * @param radius how far round it is
     * @param high   how high
     */
    public record Filler(Spot at, double along, double radius, double high) {
    }

    /** Where what is drawn of it is on the engine. */
    public interface Laid {
        /** Where {@code spot} of its section is, {@code along} the engine. */
        Vec3 at(Spot spot, double along);

        /** Which way {@code spot} of its section is from its section's nought. */
        Vec3 way(Spot spot);
    }

    /** It, {@code laid} on its engine, {@code round} flat sides round where it is round. */
    public Mesh mesh(final Laid laid, final int round) {
        final List<Mesh> made = new ArrayList<>();
        for (int i = 0; i + 1 < section.size(); i++) {
            final Vec3 from = laid.at(section.get(i), front);
            final Vec3 way = laid.at(section.get(i + 1), front).minus(from);
            made.add(new Plate(List.of(new Spot(0, 0), new Spot(way.length(), 0), new Spot(way.length(), length),
                    new Spot(0, length)), i == holed ? holes : List.of(), from, way, ALONG, thick).mesh());
        }
        made.add(end(laid, first, front + thick / 2));
        made.add(end(laid, section, front + length - thick / 2));
        filler.ifPresent(cap -> {
            final Vec3 foot = laid.at(cap.at(), cap.along());
            made.add(new Shapes(round).drum(foot, foot.plus(laid.way(new Spot(0, cap.high()))), cap.radius()));
        });
        return new Shapes(round).joined(made);
    }

    private Mesh end(final Laid laid, final List<Spot> outline, final double along) {
        return new Plate(outline, List.of(), laid.at(new Spot(0, 0), along), laid.way(new Spot(1, 0)),
                laid.way(new Spot(0, 1)), thick).mesh();
    }
}
