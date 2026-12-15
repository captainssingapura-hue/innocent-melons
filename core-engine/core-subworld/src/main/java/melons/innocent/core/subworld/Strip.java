package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A straight strip of smooth surface: so far to each side of a line from one spot to another, as high along its
 * middle as the line is, which may climb, and falling away to each side by so much for each centimetre out, as a
 * road falls from its crown. Level and without fall it is a pavement or a kerb; climbing, a ramp. It ends at its
 * two ends and its two edges.
 *
 * @param provider what provides it
 * @param world    what kind of sub-world its provider belongs to
 * @param from     where its middle line begins, and how high
 * @param to       where its middle line ends, and how high
 * @param half     how far it reaches to each side of its middle line, in centimetres
 * @param fall     how much lower it is for each centimetre out from its middle
 * @param grip     how well it grips, of one
 */
public record Strip(String provider, Leaf<?> world, Spot from, Spot to, double half, double fall, double grip)
        implements Smooth {

    public Strip {
        if (Math.hypot(to.across() - from.across(), to.along() - from.along()) == 0 || !(half > 0)) {
            throw new IllegalArgumentException("a strip some way long and some way wide: " + from + " to " + to);
        }
    }

    @Override
    public Optional<Footing> at(final double across, final double along) {
        final double ax = to.across() - from.across();
        final double az = to.along() - from.along();
        final double length = Math.hypot(ax, az);
        final double far = ((across - from.across()) * ax + (along - from.along()) * az) / length;
        final double aside = ((across - from.across()) * az - (along - from.along()) * ax) / length;
        if (far < 0 || far > length || Math.abs(aside) > half) {
            return Optional.empty();
        }
        final double grade = (to.up() - from.up()) / length;
        final double out = Math.signum(aside) * fall;
        // how the height changes going across and going along: up the line by its grade, out from it by its fall
        final double byAcross = grade * ax / length - out * az / length;
        final double byAlong = grade * az / length + out * ax / length;
        final Spot faces = new Spot(-byAcross, 1, -byAlong).unit();
        return Optional.of(new Footing(from.up() + grade * far - fall * Math.abs(aside), grip, faces));
    }
}
