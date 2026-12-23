package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * How a channel is cut across, at any place along. Its sheet is as thick square to itself however steeply it runs, so
 * thicker as it is cut.
 *
 * @param of the channel
 */
record Cutting(Channel of) {

    /** The cut at {@code along}, from the top flange's edge round to the bottom one's. */
    ChannelCut at(final double along) {
        final List<Skin.Corner> outside = new ArrayList<>();
        final List<Skin.Corner> inside = new ArrayList<>();
        half(along, 1, outside, inside);
        final List<Skin.Corner> under = new ArrayList<>();
        final List<Skin.Corner> over = new ArrayList<>();
        half(along, -1, under, over);
        outside.addAll(under.reversed());
        inside.addAll(over.reversed());
        return new ChannelCut(outside, inside);
    }

    /** Its top half ({@code up} 1) or its bottom one (-1), from the flange's edge to where the web is flat. */
    private void half(final double along, final int up, final List<Skin.Corner> outside,
                      final List<Skin.Corner> inside) {
        final Run run = of.run();
        final Section here = run.at(along);
        final Section steep = run.steep(along);
        final double back = of.outer() ? here.outer() : here.inner();
        final int out = of.outer() ? 1 : -1;
        final double edge = up > 0 ? here.top() : here.bottom();
        final double rise = up > 0 ? steep.top() : steep.bottom();
        final double drift = of.outer() ? steep.outer() : steep.inner();
        final double web = run.through(of.thick(), drift);
        final double flange = run.through(of.thick(), rise);
        final double bend = of.bend();
        final Vec3 flat = new Vec3(0, up, -up * rise).unit();
        final Vec3 side = new Vec3(out, 0, -out * drift).unit();
        final double tip = back - out * of.flange().applyAsDouble(along);
        outside.add(new Skin.Corner(new Vec3(tip, edge, along), flat));
        inside.add(new Skin.Corner(new Vec3(tip, edge - up * flange, along), flat.times(-1)));
        for (int k = 0; k <= ChannelCut.BENT; k++) {
            final double turn = Math.PI / 2 * k / ChannelCut.BENT;
            final double c = Math.cos(turn);
            final double s = Math.sin(turn);
            final Vec3 way = flat.times(c).plus(side.times(s)).unit();
            final double x = back - out * (web + bend);
            final double y = edge - up * (flange + bend);
            outside.add(new Skin.Corner(new Vec3(x + out * (web + bend) * s, y + up * (flange + bend) * c, along),
                    way));
            inside.add(new Skin.Corner(new Vec3(x + out * bend * s, y + up * bend * c, along), way.times(-1)));
        }
    }
}
