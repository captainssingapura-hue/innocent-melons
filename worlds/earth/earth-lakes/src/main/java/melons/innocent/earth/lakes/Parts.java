package melons.innocent.earth.lakes;

import java.util.Comparator;
import java.util.List;

/**
 * Lakes of which some are parts of others: a bay a map has by itself, besides the whole lake it is in. Its water is as
 * high as the whole's, though most of what is round it is open water and no shore.
 *
 * @param lakes them
 */
record Parts(List<Lake> lakes) {

    /** All of them, the largest first, the parts as high as what they are parts of. */
    List<Lake> level() {
        final List<Lake> all = lakes.stream().sorted(Comparator.comparingDouble(Lake::km).reversed()).toList();
        return all.parallelStream().map(lake -> all.stream().takeWhile(other -> other.km() > lake.km()).filter(other ->
                other.covers(lake.at().north(), lake.at().east())).findFirst().map(whole -> lake.at(whole.level()))
                .orElse(lake)).toList();
    }
}
