package melons.innocent.road.sections.making;

import melons.innocent.road.sections.Step;

import java.util.List;

/** How a road rises and falls, once it is known where it goes. Part of making a specification. */
@FunctionalInterface
public interface Rising {

    /** How its slope changes along {@code road}, that is drawn but for that. */
    List<Step> slopes(Trace road);
}
