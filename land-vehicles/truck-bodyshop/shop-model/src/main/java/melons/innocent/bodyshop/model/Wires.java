package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.GrilleLines;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Pressing;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A net of flat wires, up and across, on a face, within an outline that goes in nowhere: so far apart, those across
 * lying on those up.
 *
 * @param within the outline
 * @param laid   the face
 * @param mesh   how far apart they are and how wide
 * @param thick  how thick each is
 */
record Wires(List<Spot> within, Pressing.Laid laid, GrilleLines.Mesh mesh, double thick) {

    /** How far apart the places are that a wire is bent at. */
    private static final double BENT = 8;

    /** Them as one form. */
    Mesh mesh(final Vec3 outward) {
        final List<Mesh> all = new ArrayList<>();
        final double wide = mesh.wide() / 2;
        final List<Spot> turned = within.stream().map(s -> new Spot(s.v(), s.u())).toList();
        for (final double u : apart(within)) {
            final Spot in = across(within, u);
            all.add(wire(in, (v, side) -> new Under(laid, outward, 0).at(new Spot(u + side * wide, v))));
        }
        for (final double v : apart(turned)) {
            final Spot in = across(turned, v);
            all.add(wire(in, (u, side) -> new Under(laid, outward, -thick).at(new Spot(u, v + side * wide))));
        }
        return new Blocks().joined(all);
    }

    /** Where a wire is, so far along it, on its one edge or its other. */
    private interface Along {
        Vec3 at(double far, int side);
    }

    private Mesh wire(final Spot from, final Along along) {
        final int steps = Math.max(1, (int) Math.ceil((from.v() - from.u()) / BENT));
        final List<List<Vec3>> rows = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double far = from.u() + (from.v() - from.u()) * k / steps;
            rows.add(List.of(along.at(far, -1), along.at(far, 1)));
        }
        return new Sheet(rows, thick).mesh();
    }

    /** How far on each wire is, as many each side of the middle. */
    private List<Double> apart(final List<Spot> round) {
        final double least = round.stream().mapToDouble(Spot::u).min().orElseThrow();
        final double most = round.stream().mapToDouble(Spot::u).max().orElseThrow();
        final int many = (int) ((most - least) / mesh.apart());
        final List<Double> all = new ArrayList<>();
        for (int k = 0; k < many; k++) {
            all.add((least + most) / 2 + (k - (many - 1) / 2.0) * mesh.apart());
        }
        return all;
    }

    /** From how high to how high {@code round} is, {@code u} on. */
    private Spot across(final List<Spot> round, final double u) {
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (int k = 0; k < round.size(); k++) {
            final Spot a = round.get(k);
            final Spot b = round.get((k + 1) % round.size());
            if (Math.min(a.u(), b.u()) <= u && Math.max(a.u(), b.u()) > u) {
                final double v = a.v() + (b.v() - a.v()) * (u - a.u()) / (b.u() - a.u());
                low = Math.min(low, v);
                high = Math.max(high, v);
            }
        }
        return new Spot(low, high);
    }
}
