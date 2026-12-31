package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.figures.walked.LifeFlier;

import java.util.ArrayList;
import java.util.List;

/**
 * The figures that draw themselves, of which the bench wears one or none: the shelled robot and the framed one, both
 * on the card from the start, the one drawn that the engines are told is worn. With none worn the flight draws its
 * own figure, the bot or the robot dog, as if this were not there. Whoever opens the bench may add figures of their
 * own after the two.
 */
public final class FigureWorn implements SelfDrawn {

    private final Engines engines;
    private final List<SelfDrawn> all;
    private final List<String> names;
    private final List<Double> shares;

    /** Whichever {@code engines} are told is worn. */
    public FigureWorn(final Engines engines) {
        this(engines, List.of());
    }

    /** The same, with {@code more} to wear after the two robots. */
    public FigureWorn(final Engines engines, final List<Figured> more) {
        this.engines = engines;
        final List<SelfDrawn> figures = new ArrayList<>(List.of(new LifeFlier("shelled"), new LifeFlier("framed")));
        final List<String> called = new ArrayList<>(List.of("the shelled robot", "the framed robot"));
        final List<Double> sized = new ArrayList<>(List.of(1.0, 1.0));
        for (final Figured one : more) {
            figures.add(one.figure());
            called.add(one.name());
            sized.add(one.share());
        }
        this.all = List.copyOf(figures);
        this.names = List.copyOf(called);
        this.shares = List.copyOf(sized);
    }

    /** What each is called, in their order. */
    public List<String> names() {
        return names;
    }

    /** How big the engines are to take whichever is worn, of their full size: all of it, with none worn. */
    public double share() {
        return engines.worn() > 0 ? shares.get(Math.min(all.size(), engines.worn()) - 1) : 1;
    }

    private SelfDrawn worn() {
        return all.get(Math.max(1, Math.min(all.size(), engines.worn())) - 1);
    }

    @Override
    public boolean draws() {
        return engines.worn() > 0;
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        all.forEach(one -> one.carded(card, laid));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final Flier flier) {
        worn().drawn(pass, camera, flier);
    }

    @Override
    public void readied(final Flier flier) {
        worn().readied(flier);
    }

    @Override
    public Vec3 eyes(final Flier flier) {
        return worn().eyes(flier);
    }

    @Override
    public double head() {
        return worn().head();
    }

    @Override
    public void uncarded() {
        all.forEach(SelfDrawn::uncarded);
    }
}
