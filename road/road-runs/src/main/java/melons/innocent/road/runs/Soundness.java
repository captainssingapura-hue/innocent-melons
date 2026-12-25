package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What is wrong with a ski area's design by itself: a name used twice; a stretch or a lift at a joint there is none of;
 * a run along a stretch there is none of, or whose stretches do not follow one another; a stretch no run goes along;
 * stretches that go round, so something is skied down for ever; a top something comes down to and a foot something
 * goes on from; a joint with a way to it and none down from it that is no foot; and a lift's top with no run down.
 *
 * @param area the area
 */
record Soundness(SkiArea area) implements StatelessFunctionalObject {

    List<String> problems() {
        final List<String> problems = new ArrayList<>();
        twice(problems, area.joints().stream().map(Joint::name).toList(), "joint");
        twice(problems, area.stretches().stream().map(Stretch::name).toList(), "stretch");
        twice(problems, area.runs().stream().map(Run::name).toList(), "run");
        twice(problems, area.lifts().stream().map(Lift::name).toList(), "lift");
        for (final Stretch stretch : area.stretches()) {
            missing(problems, stretch.name(), stretch.from());
            missing(problems, stretch.name(), stretch.to());
            if (area.along(stretch.name()).isEmpty()) {
                problems.add("no run goes along " + stretch.name());
            }
        }
        for (final Lift lift : area.lifts()) {
            missing(problems, lift.name(), lift.from());
            missing(problems, lift.name(), lift.to());
            if (area.stretches().stream().noneMatch(stretch -> stretch.from().equals(lift.to()))) {
                problems.add(lift.name() + " sets down at " + lift.to() + ", which no run goes down from");
            }
        }
        area.runs().forEach(run -> followed(problems, run));
        if (problems.isEmpty()) {
            joined(problems);
        }
        return List.copyOf(problems);
    }

    private void twice(final List<String> problems, final List<String> names, final String what) {
        final Set<String> seen = new HashSet<>();
        names.stream().filter(name -> !seen.add(name)).forEach(name -> problems.add("two " + what + "s called "
                + name));
    }

    private void missing(final List<String> problems, final String whose, final String joint) {
        if (area.joint(joint).isEmpty()) {
            problems.add(whose + " is at " + joint + ", and there is no such joint");
        }
    }

    private void followed(final List<String> problems, final Run run) {
        String at = null;
        for (final String name : run.stretches()) {
            final Stretch stretch = area.stretch(name).orElse(null);
            if (stretch == null) {
                problems.add(run.name() + " goes along " + name + ", and there is no such stretch");
                return;
            }
            if (at != null && !at.equals(stretch.from())) {
                problems.add(run.name() + " comes to " + at + " and goes on along " + name + ", which leaves "
                        + stretch.from());
            }
            at = stretch.to();
        }
    }

    private void joined(final List<String> problems) {
        if (area.skied().order().isEmpty()) {
            problems.add("its stretches go round: something is skied down for ever");
        }
        for (final Joint joint : area.joints()) {
            final boolean entered = area.stretches().stream().anyMatch(stretch -> stretch.to().equals(joint.name()));
            final boolean left = area.stretches().stream().anyMatch(stretch -> stretch.from().equals(joint.name()));
            if (joint.kind() == Joint.Kind.TOP && entered) {
                problems.add(joint.name() + " is a top, and a stretch comes down to it");
            }
            if (joint.kind() == Joint.Kind.FOOT && left) {
                problems.add(joint.name() + " is a foot, and a stretch goes on from it");
            }
            if (joint.kind() != Joint.Kind.FOOT && entered && !left) {
                problems.add(joint.name() + " is come down to, has no way on, and is no foot");
            }
            if (!entered && !left && area.lifts().stream().noneMatch(lift -> lift.from().equals(joint.name())
                    || lift.to().equals(joint.name()))) {
                problems.add("nothing is at " + joint.name());
            }
        }
    }
}
