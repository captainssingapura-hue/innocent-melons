package com.example.fxsuite.vulkan.worked;

/**
 * The real sky's figures, the one place they are kept, each in candelas a square metre (nits). A light is said as
 * the brightness of a white matt surface square to it, which is how much light falls on it, in lux, over pi; what is
 * seen (the sky behind everything, the sun's and the moon's own faces) is said as it is seen. The figures are from
 * general knowledge of daylight and night, not from a survey, and are rounded.
 *
 * <ul>
 *   <li>{@code sun}: the sun high in a clear sky, some 100,000 lux on what faces it, so 32,000; lower near level,
 *       through more air ({@link Truly}).</li>
 *   <li>{@code skyLight}: the light of a clear sky alone on everything, the sun high: some 12,500 lux, so 4,000;
 *       less as the sun sinks, down through the twilights to the night's.</li>
 *   <li>{@code skySeen}: a clear sky as it is seen, the sun high, one figure for all of it, between the zenith's
 *       few thousand and the horizon's much more: 13,000 taken, its colour a clear blue, so it comes out on the
 *       screen at the sunny exposure as a mid blue a little short of saturated, as a photograph has it.</li>
 *   <li>{@code moon}: a full moon high, some 0.25 lux, so 0.08; times how much of it is lit.</li>
 *   <li>{@code nightLight}: a clear night with no moon, some 0.001 lux from the stars and the air's own glow, so
 *       0.0003.</li>
 *   <li>{@code nightSeen}: such a night's sky seen, 0.0002 to 0.001; 0.0005 taken.</li>
 *   <li>{@code sunDisc}: the sun's own face, truly some 1.6 thousand million; held to 64,000, under the 65,504 the
 *       wide picture keeps at most, so it is the brightest thing there is but not truly so bright.</li>
 *   <li>{@code moonDisc}: the full moon's own face, some 2,500.</li>
 * </ul>
 */
public record Luminances(double sun, double skyLight, double skySeen, double moon, double nightLight,
                         double nightSeen, double sunDisc, double moonDisc) {

    /** The figures as above. */
    public Luminances() {
        this(32_000, 4_000, 13_000, 0.08, 0.0003, 0.0005, 64_000, 2_500);
    }
}
