package melons.innocent.quality.gate;

import com.homing_labs.cq.core.def.Excuse;
import melons.innocent.quality.NoRegexes;

/**
 * It used a regex when the rule came, on 21 December 2026, and is let off as it stood then. Each is to be worked off:
 * once one uses none its exemption is stale, fails the gate, and goes; and nothing new is to have one.
 */
record BeforeTheRule() implements Excuse<NoRegexes> {
}
