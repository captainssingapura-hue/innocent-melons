package melons.innocent.sound.core;

/**
 * A plain Fourier transform of a stretch of sound, to see what it is made of: the stretch windowed by Hann's window so
 * its ends do not ring, then the radix-two transform, in place, its turns worked out once by the strict sine and
 * cosine, so the same sound gives the same spectrum everywhere. Of so many samples, a power of two; a shorter stretch
 * is filled out with nothing, a longer one cut to its last so many.
 */
public final class Fourier {

    private final int size;
    private final double[] cos;
    private final double[] sin;
    private final double[] window;

    /** A transform of {@code size} samples, a power of two. */
    public Fourier(final int size) {
        if (size < 2 || Integer.bitCount(size) != 1) {
            throw new IllegalArgumentException("a transform of a power of two samples: " + size);
        }
        this.size = size;
        this.cos = new double[size / 2];
        this.sin = new double[size / 2];
        this.window = new double[size];
        for (int i = 0; i < size / 2; i++) {
            cos[i] = StrictMath.cos(2 * StrictMath.PI * i / size);
            sin[i] = -StrictMath.sin(2 * StrictMath.PI * i / size);
        }
        for (int i = 0; i < size; i++) {
            window[i] = 0.5 - 0.5 * StrictMath.cos(2 * StrictMath.PI * i / (size - 1));
        }
    }

    /** How many samples it takes. */
    public int size() {
        return size;
    }

    /** What {@code samples}, at {@code rate} samples a second, are made of. */
    public Spectrum spectrum(final double[] samples, final int rate) {
        final double[] re = new double[size];
        final double[] im = new double[size];
        final int from = Math.max(0, samples.length - size);
        for (int i = 0; i < size && from + i < samples.length; i++) {
            re[i] = samples[from + i] * window[i];
        }
        transformed(re, im);
        final double[] how = new double[size / 2 + 1];
        for (int k = 0; k <= size / 2; k++) {
            // a full-scale sine comes to one: the window's mean of a half takes a quarter of the size
            how[k] = Math.sqrt(re[k] * re[k] + im[k] * im[k]) * 4 / size;
        }
        return new Spectrum(how, rate, size);
    }

    private void transformed(final double[] re, final double[] im) {
        for (int i = 1, j = 0; i < size; i++) {
            int bit = size >> 1;
            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }
            j ^= bit;
            if (i < j) {
                final double r = re[i];
                re[i] = re[j];
                re[j] = r;
                final double m = im[i];
                im[i] = im[j];
                im[j] = m;
            }
        }
        for (int span = 2; span <= size; span <<= 1) {
            final int stride = size / span;
            for (int at = 0; at < size; at += span) {
                for (int k = 0; k < span / 2; k++) {
                    final double c = cos[k * stride];
                    final double s = sin[k * stride];
                    final int a = at + k;
                    final int b = a + span / 2;
                    final double tr = re[b] * c - im[b] * s;
                    final double ti = re[b] * s + im[b] * c;
                    re[b] = re[a] - tr;
                    im[b] = im[a] - ti;
                    re[a] += tr;
                    im[a] += ti;
                }
            }
        }
    }
}
