package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Slid;

/** How the land goes from fine to plain across a band, whatever shape the band has, as {@code given} is told of it. */
record Ramp(Slid given) {

    /** How fine the land is {@code away} off, of one: one before the band begins and nothing where it ends. */
    Real share(final Real away) {
        final Real wide = given.band().up();
        final Real evenly = given.band().across().plus(wide).less(away).over(wide).held(0, 1);
        final Real gently = evenly.times(evenly).times(new Real(3).less(evenly.times(2)));
        return evenly.mixed(gently, given.band().along());
    }
}
