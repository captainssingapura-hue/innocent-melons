package melons.innocent.grounds.stated;

import melons.innocent.grounds.real.Covering;

import java.util.Set;

/**
 * A land as it is of itself, as far as whoever states it otherwise is to know.
 *
 * @param name    the place's name
 * @param lowest  how high its lowest is, in metres over the sea
 * @param highest how high its highest is
 * @param lines   where snow, bare ground and trees begin and end
 * @param offered which parts of it may be there; one that is not among them it has none of
 */
public record Natural(String name, double lowest, double highest, Covering lines, Set<Part> offered) {

    public Natural {
        offered = Set.copyOf(offered);
    }
}
