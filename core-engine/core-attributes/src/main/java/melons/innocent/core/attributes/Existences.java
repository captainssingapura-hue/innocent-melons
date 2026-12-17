package melons.innocent.core.attributes;

import java.util.Map;
import java.util.Set;

/** Where existences are had from, as they are reached. */
public interface Existences {

    /** Those of {@code wanted} that there are. Many are asked for at once, so that they may be fetched together. */
    Map<Id, Existence> found(Set<Id> wanted);
}
