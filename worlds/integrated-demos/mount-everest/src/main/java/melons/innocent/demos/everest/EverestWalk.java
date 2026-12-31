package melons.innocent.demos.everest;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.towers.core.Tower;
import melons.innocent.tenancies.brands.SignsFile;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** Mount Everest, walked and flown over from its base camp, with what is built there. */
public final class EverestWalk {

    public static void main(final String[] args) throws IOException {
        new EverestWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return walk().outing();
    }

    /** The walk of it. */
    public BaseWalk walk() {
        final RealLand real = new EverestLand().land();
        final Tower tower = new Tower();
        final OnEverest built = new OnEverest(real, tower, new SignsFile("everest").overrides());
        built.street().unread().forEach(problem -> System.err.println("the file of signs: " + problem));
        return new BaseWalk(new Mapped(real).base("Mount Everest, from real elevation data, and what is built there",
                built.kinds(), built.composed(), built.lettings(), built.furniture(), built.camp().start()));
    }
}
