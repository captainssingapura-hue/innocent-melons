package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.shade.Taken;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.term.Toward;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A bake's pictures made of what was drawn for each, evened: a colour the mean of the colours, as a screen shows them,
 * which is how a surface's own patterns come to their average; a facing the mean of the facings, made one long again;
 * how high, how shaded, how much its own and how high its horizon the mean of each, over what of a point the thing
 * covers; and its cover.
 */
record Composed(Order order, Map<Taken.What, Evened> all, Optional<Evened> own) {

    private static final int SOLID = 0xff << 24;
    private static final double BRIGHTEST = 255;

    Bake bake() {
        final Evened any = all.values().iterator().next();
        final int points = order.width() * order.height();
        final boolean[] full = new boolean[points];
        int covered = 0;
        for (int point = 0; point < points; point++) {
            full[point] = any.cover(point) > 0;
            covered += full[point] ? 1 : 0;
        }
        if (covered == 0) {
            throw new IllegalArgumentException("nothing is seen through the plane: " + order.view());
        }
        final List<int[]> pictures = order.facts().stream().map(fact -> picture(fact, points)).toList();
        if (covered < points) {
            pictures.forEach(picture -> new Spread(order.width(), order.height()).over(picture, full));
        }
        return new Bake(order.width(), order.height(), order.facts(), pictures, mean(points));
    }

    private int[] picture(final Fact fact, final int points) {
        final int[] picture = new int[points];
        for (int point = 0; point < points; point++) {
            picture[point] = switch (fact) {
                case COLOUR -> SOLID | colour(all.get(Taken.What.COLOUR), point);
                case FACING -> SOLID | facing(all.get(Taken.What.FACING), point);
                case RELIEF -> relief(all.get(Taken.What.SHAPE), point);
                case HORIZON -> horizon(all.get(Taken.What.SIDES), all.get(Taken.What.ENDS), point);
            };
        }
        return picture;
    }

    private int colour(final Evened of, final int point) {
        return eight(of.mean(point, 0)) << 16 | eight(of.mean(point, 1)) << 8 | eight(of.mean(point, 2));
    }

    private int horizon(final Evened sides, final Evened ends, final int point) {
        return Toward.RIGHT.packed(sides.mean(point, 0)) | Toward.LEFT.packed(sides.mean(point, 1))
                | Toward.UP.packed(ends.mean(point, 0)) | Toward.DOWN.packed(ends.mean(point, 1));
    }

    private int facing(final Evened of, final int point) {
        final Vec3 mean = new Vec3(2 * of.mean(point, 0) - 1, 2 * of.mean(point, 1) - 1, 2 * of.mean(point, 2) - 1);
        // of ways that come to nothing together, straight out
        final Vec3 way = of.cover(point) > 0 && mean.length() > 1e-3 ? mean.unit() : new Vec3(0, 0, 1);
        return eight(0.5 + 0.5 * way.x()) << 16 | eight(0.5 + 0.5 * way.y()) << 8 | eight(0.5 + 0.5 * way.z());
    }

    private int relief(final Evened of, final int point) {
        final int shares = Share.HEIGHT.packed(high(of, point)) | Share.SHADE.packed(of.mean(point, 2))
                | Share.COVER.packed(of.cover(point));
        return shares | own.map(untold -> Share.OWN.packed((untold.mean(point, 0) + untold.mean(point, 1)
                + untold.mean(point, 2)) / 3)).orElse(0);
    }

    /** How high the thing is at a point: drawn in two parts, so many of 255 and what is left over. */
    private double high(final Evened of, final int point) {
        return of.mean(point, 0) + of.mean(point, 1) / BRIGHTEST;
    }

    /** How high it is on the whole, over all it covers; half way, where that was not asked. */
    private double mean(final int points) {
        final Evened of = all.get(Taken.What.SHAPE);
        if (of == null) {
            return 0.5;
        }
        double sum = 0;
        double covered = 0;
        for (int point = 0; point < points; point++) {
            sum += high(of, point) * of.cover(point);
            covered += of.cover(point);
        }
        return sum / covered;
    }

    private int eight(final double share) {
        return (int) Math.round(Math.clamp(share, 0, 1) * BRIGHTEST);
    }
}
