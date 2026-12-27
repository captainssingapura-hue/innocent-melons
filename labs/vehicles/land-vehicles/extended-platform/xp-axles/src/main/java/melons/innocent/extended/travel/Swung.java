package melons.innocent.extended.travel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.moving.Moved;

/**
 * Something held at both its ends, each of which has gone somewhere else: turned the least that points it from the one
 * to the other.
 *
 * @param foot    where its one end was
 * @param top     where its other was
 * @param footNow where the one is
 * @param topNow  where the other is
 */
public record Swung(Vec3 foot, Vec3 top, Vec3 footNow, Vec3 topNow) {

    /** As long as it was: its foot where that is now, pointing at where its top is. */
    public Moved moved() {
        return swung(1);
    }

    /** Drawn out or pushed together along its line, so that both its ends are where they are now. */
    public Moved stretched() {
        return swung(topNow.minus(footNow).length() / top.minus(foot).length());
    }

    private Moved swung(final double longer) {
        final Vec3 on = footNow.minus(foot);
        final Vec3 way = top.minus(foot).unit();
        final Moved tipped = new Tipped(foot, top, topNow.minus(on)).moved();
        return new Moved(p -> tipped.of(p.plus(way.times(p.minus(foot).dot(way) * (longer - 1)))).plus(on));
    }
}
