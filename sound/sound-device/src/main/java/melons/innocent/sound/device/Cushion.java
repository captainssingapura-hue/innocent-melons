package melons.innocent.sound.device;

/**
 * What waits between the run and the speakers. The run makes its sound in bursts, a frame's steps at once, while the
 * speakers take it evenly; so some three frames of it wait here. The speakers' side never clicks:
 *
 * <ul>
 *   <li>Nothing is heard until as much as it is to hold has come, and then it fades in.</li>
 *   <li>Where it is nearly dry it fades out, and back in once there is enough again; where it is dry it is silent,
 *       and waits to be as full as at the start before it is heard again.</li>
 *   <li>Where the run gets ahead, more coming than it is to hold, it fades out, lets go of what it has too much of
 *       from the oldest, and fades back in: the run is never held up, and it never grows without bound.</li>
 * </ul>
 *
 * The run's samples are as they were: only what the speakers hear is faded. Given samples on one thread and taken on
 * another, so each of its doings is held to one at a time. In samples.
 */
public final class Cushion {

    private final double[] ring;
    private final int holds;
    private final int fade;
    private int read;
    private int count;
    private double gain;
    private boolean heard;
    private int dropping;
    private long dry;
    private long dropped;

    /** Holding {@code holds} samples as a rule and twice that at the most, fading over {@code fade}. */
    public Cushion(final int holds, final int fade) {
        if (holds < 1 || fade < 1 || fade * 2 > holds) {
            throw new IllegalArgumentException("a cushion holding more than it fades over: " + holds + ", " + fade);
        }
        this.holds = holds;
        this.fade = fade;
        this.ring = new double[2 * holds];
    }

    /** {@code samples} after what came before. */
    public synchronized void put(final double[] samples) {
        for (final double s : samples) {
            if (count == ring.length) {
                // past what it can ever hold: the oldest goes at once, faded or not; only where nothing drains it
                read = (read + 1) % ring.length;
                count--;
                dropped++;
            }
            ring[(read + count) % ring.length] = s;
            count++;
        }
        if (count > holds + holds / 2 && dropping == 0) {
            dropping = count - holds;
        }
    }

    /** The next {@code into.length} samples as the speakers are to hear them, into {@code into}. */
    public synchronized void take(final double[] into) {
        for (int i = 0; i < into.length; i++) {
            if (dropping > 0 && gain <= 0) {
                final int gone = Math.min(dropping, count);
                read = (read + gone) % ring.length;
                count -= gone;
                dropped += gone;
                dropping = 0;
            }
            if (!heard && count >= holds) {
                heard = true;
            }
            if (!heard || count == 0) {
                if (heard) {
                    dry++;
                }
                heard = false;
                gain = 0;
                into[i] = 0;
                continue;
            }
            final double s = ring[read];
            read = (read + 1) % ring.length;
            count--;
            final boolean low = count < fade || dropping > 0;
            gain = low ? Math.max(0, gain - 1.0 / fade) : Math.min(1, gain + 1.0 / fade);
            into[i] = s * gain;
        }
    }

    /** How many samples wait in it. */
    public synchronized int waiting() {
        return count;
    }

    /** How many times it has run dry while it was heard. */
    public synchronized long dry() {
        return dry;
    }

    /** How many samples it has let go of, the run being ahead. */
    public synchronized long dropped() {
        return dropped;
    }
}
