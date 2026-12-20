package com.example.fxsuite.vulkan.worked;

import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.sky.Sky;
import com.example.fxsuite.vulkan.sky.Stands;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The light and the sky as they truly are, in candelas a square metre, worked out from where the sun and the moon
 * stand by the real sky's figures ({@link Luminances}); over ground whose own colour is {@code ground}, a share of
 * the light on it, for what mirrors to mirror from below. For a frame whose brightness is true; the figures as they
 * always were are {@link Daylight}'s.
 *
 * <ul>
 *   <li>The sun, while it is up, is the light that casts shadows, dimmer and redder the more air it shines through
 *       (by the air's depth along the way to it), going out as it sets.</li>
 *   <li>The sky's light on everything goes by how high the sun is, evenly in its logarithm between figures for so
 *       many heights, from the high sun's down through the twilights to the night's; nothing jumps.</li>
 *   <li>The moon takes the sun's place once the sun has set, coming in as the sun sinks to six degrees under, as
 *       bright as a full moon times how much of it is lit, and dimmed by the air as the sun is; it lights the sky
 *       as the sun does, as much less.</li>
 * </ul>
 */
public record Truly(Luminances figures, Vec3 ground) {

    /** The lowest a light is taken to shine from, in degrees above level, so shadows end somewhere. */
    private static final double LOWEST = 3;
    /** How far under the horizon the day has all gone, degrees, and how far over it has all come. */
    private static final double TWILIGHT = 6;

    /** The real sky over grass. */
    public Truly() {
        this(new Luminances(), new Vec3(0.18, 0.22, 0.12));
    }

    /** The light and the sky under {@code sky}. */
    public Daylight under(final Sky sky) {
        final double high = sky.sun().high();
        final double sunny = eased(-1, 2, high);
        final double moony = eased(-1, -TWILIGHT, high) * eased(-1, 2, sky.moon().high()) * sky.moonLit();
        final Stands from;
        final Vec3 shining;
        if (sunny > 0) {
            from = sky.sun();
            shining = through(high).times(figures.sun() * sunny);
        } else if (moony > 0) {
            from = sky.moon();
            shining = through(sky.moon().high()).times(figures.moon() * moony);
        } else {
            from = new Stands(90, 0);
            shining = new Vec3(0, 0, 0);
        }
        final double moonSky = moony * figures.moon() * figures.skyLight() / figures.sun();
        final Vec3 ambient = coloured(ambient(high), skyLight(high) + moonSky);
        final Vec3 seen = coloured(seen(high), (skyLight(high) + moonSky) * figures.skySeen() / figures.skyLight());
        final Light light = new Light(new Vec3(0, -1, 0), shining, ambient).sunAt(Math.max(from.high(), LOWEST),
                from.round());
        final double falls = Math.sin(Math.toRadians(Math.max(from.high(), 0)));
        final Vec3 under = shining.times(falls).plus(ambient);
        return new Daylight(new Light(light.sunTowards(), shining, ambient, seen,
                new Vec3(ground.x() * under.x(), ground.y() * under.y(), ground.z() * under.z())), seen);
    }

    /**
     * The light and the sky set by hand: by day the sun {@code high} degrees above level and {@code round} round;
     * by night, a full moon there and the sun well down.
     */
    public Daylight set(final double high, final double round, final boolean night) {
        return under(night ? new Sky(new Stands(-30, round), new Stands(high, round), 1)
                : new Sky(new Stands(high, round), new Stands(-30, round), 0));
    }

    /**
     * The sky's light on everything with the sun {@code high} degrees above level: between the figures for so many
     * heights, evenly in their logarithms; the night's under eighteen degrees down.
     */
    public double skyLight(final double high) {
        final double[] heights = {-18, -12, -6, -3, 0, 5, 10, 20, 30, 60, 90};
        final double[] shares = {0, 0, 0, 0.0037, 0.0375, 0.175, 0.3, 0.5, 0.65, 0.9, 1};
        final double night = figures.nightLight();
        final double[] lights = new double[heights.length];
        for (int at = 0; at < heights.length; at++) {
            lights[at] = Math.max(night, shares[at] * figures.skyLight());
        }
        lights[1] = night * 10;
        lights[2] = Math.max(night, figures.skyLight() / 4000);
        if (high <= heights[0]) {
            return lights[0];
        }
        for (int at = 1; at < heights.length; at++) {
            if (high <= heights[at]) {
                final double share = (high - heights[at - 1]) / (heights[at] - heights[at - 1]);
                return Math.exp(Math.log(lights[at - 1]) * (1 - share) + Math.log(lights[at]) * share);
            }
        }
        return lights[heights.length - 1];
    }

    /**
     * How much of a light high above comes through the air from {@code high} degrees above level, to each colour:
     * all of it from straight overhead, a white a little yellow; less and redder the more air there is along the way,
     * the air's depth reckoned as Kasten and Young have it.
     */
    public Vec3 through(final double high) {
        final double up = Math.max(high, -1);
        final double air = 1 / (Math.sin(Math.toRadians(up)) + 0.50572 * Math.pow(up + 6.07995, -1.6364));
        final double whole = Math.pow(0.7, Math.pow(air, 0.678) - 1);
        return new Vec3(1.0 * Math.exp(-0.012 * (air - 1)), 0.98 * Math.exp(-0.03 * (air - 1)),
                0.95 * Math.exp(-0.075 * (air - 1))).times(whole);
    }

    /**
     * The colour of the sky's light on everything, the sun so high: bluish by day, warm about sunset, blue by
     * night.
     */
    private Vec3 ambient(final double high) {
        return mixed(new Vec3(0.55, 0.62, 1.0), mixed(new Vec3(0.82, 0.9, 1.0), new Vec3(1.0, 0.62, 0.42),
                0.55 * Math.max(0, 1 - Math.abs(high) / 8)), eased(-TWILIGHT, TWILIGHT, high));
    }

    /** The colour of the sky as it is seen, the sun so high. */
    private Vec3 seen(final double high) {
        return mixed(new Vec3(0.3, 0.4, 1.0), mixed(new Vec3(0.18, 0.34, 1.0), new Vec3(1.0, 0.6, 0.42),
                0.55 * Math.max(0, 1 - Math.abs(high) / 8)), eased(-TWILIGHT, TWILIGHT, high));
    }

    /** {@code colour}, made as bright to the eye as {@code candelas}. */
    private Vec3 coloured(final Vec3 colour, final double candelas) {
        return colour.times(candelas / (0.2126 * colour.x() + 0.7152 * colour.y() + 0.0722 * colour.z()));
    }

    /** From nothing at {@code from} to 1 at {@code to}, gently at each end; nothing before and 1 after. */
    private double eased(final double from, final double to, final double at) {
        final double t = Math.clamp((at - from) / (to - from), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private Vec3 mixed(final Vec3 one, final Vec3 other, final double share) {
        return one.times(1 - share).plus(other.times(share));
    }
}
