package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Tube;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;

/**
 * An area marked on a land, to be picked out where the land is drawn: its name, and its outline going round, each
 * corner so far across and along the land from its middle, in centimetres. Picked out, it is a fence of light standing
 * on the land all round it: a bar along the ground, a thinner one overhead, and a post every few metres, each
 * following the land's own height, so it shows where the land rises and falls under what was marked.
 *
 * @param name   what it is called
 * @param across each corner, how far across
 * @param along  each corner, how far along
 */
public record Highlighted(String name, double[] across, double[] along) {

    /** How far apart the places along its outline are, how high its fence stands, and how thick its bars are. */
    private static final double APART = 200;
    private static final double TALL = 300;
    private static final double BAR = 9;
    private static final double WIRE = 5;
    private static final int ROUND = 5;

    public Highlighted {
        if (across.length != along.length || across.length < 3) {
            throw new IllegalArgumentException("an area has three corners at least: " + name);
        }
    }

    /** Its middle: across, how high the land is there, and along. */
    public Vec3 middle(final Relief land) {
        final double x = java.util.Arrays.stream(across).average().orElse(0);
        final double z = java.util.Arrays.stream(along).average().orElse(0);
        return new Vec3(x, land.high(x, z), z);
    }

    /** The places its fence stands at, going round, each on the land. */
    public List<Vec3> round(final Relief land) {
        final List<Vec3> round = new ArrayList<>();
        for (int corner = 0; corner < across.length; corner++) {
            final int next = (corner + 1) % across.length;
            final double run = Math.hypot(across[next] - across[corner], along[next] - along[corner]);
            final int pieces = Math.max(1, (int) Math.ceil(run / APART));
            for (int piece = 0; piece < pieces; piece++) {
                final double x = across[corner] + (across[next] - across[corner]) * piece / pieces;
                final double z = along[corner] + (along[next] - along[corner]) * piece / pieces;
                round.add(new Vec3(x, land.high(x, z), z));
            }
        }
        return round;
    }

    /** Its fence as one mesh, about its middle. */
    public Mesh fenced(final Relief land) {
        final Vec3 middle = middle(land);
        final List<Vec3> round = round(land);
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int at = 0; at < round.size(); at++) {
            final Vec3 here = round.get(at).minus(middle);
            final Vec3 next = round.get((at + 1) % round.size()).minus(middle);
            final Vec3 up = new Vec3(0, TALL, 0);
            new Tube(here.plus(new Vec3(0, BAR, 0)), next.plus(new Vec3(0, BAR, 0)), BAR, ROUND).formed(forming);
            new Tube(here.plus(up), next.plus(up), WIRE, ROUND).formed(forming);
            if (at % 2 == 0) {
                new Tube(here, here.plus(up), WIRE, ROUND).formed(forming);
            }
        }
        return forming.formed();
    }

    /** The lowest and the highest the land is along its outline. */
    public double lowest(final Relief land) {
        return round(land).stream().mapToDouble(Vec3::y).min().orElse(0);
    }

    public double highest(final Relief land) {
        return round(land).stream().mapToDouble(Vec3::y).max().orElse(0);
    }
}
