package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.example.fxsuite.vulkan.bench.Dial;
import melons.innocent.vehicles.mocks.Cargo;

/**
 * What of an aircraft is set in the console: how much is done for whoever flies it, how a controller's sticks are
 * taken, whether its engine runs, and what an aeroplane's autopilot holds. Read by the steps, from one thread.
 */
final class AirDials {

    private static final String ITSELF = "by themselves";
    /** Which of the engine's is that the first fails as it lifts off. */
    private static final int LIFTING = 6;

    private final Dial engine = new Dial("An aircraft's engines", List.of("running", "failed",
            "the first from the left failed", "the second failed", "the third failed", "the fourth failed",
            "the first fails as it lifts off"), 0);
    private final Dial tail = new Dial("A helicopter's tail rotor", List.of("driven", "no longer driven"), 0);
    private final Dial slung = new Dial("Under a helicopter, on its hook (H)", Stream.concat(Stream.of("nothing"),
            Stream .of(Cargo.values()).map(Cargo::title)).toList(), 0);
    private final Dial ground = new Dial("Flown, over the ground", new Help(0, 0, 0).grounds(), 0);
    private final Dial up = new Dial("Flown, up and down", new Help(0, 0, 0).ups(), 0);
    private final Dial round = new Dial("Flown, turning", new Help(0, 0, 0).rounds(), 0);
    private final Dial pad = new Dial("A controller's sticks", List.of("as a drone's: left up, down and round",
            "as a game's: triggers up and down"), 0);
    private final Dial hand = new Dial("An aeroplane, by hand", List.of("As suits what flies it",
            "Let go it goes on level", "Let go it stays as it leans", "Its surfaces, no more"), 0);
    private final Dial hop = new Dial("What stands in the air, by itself", List.of("begun by P: 1 km on", "3 km on",
            "10 km on", "back to where it began"), 0);
    private final Setting heading = new Setting(new Dial("Its autopilot: heading, degrees", 0, 359, 0),
            Settings.HEADING);
    private final Setting height = new Setting(new Dial("Its autopilot: metres over where it began", 0, 12_500, 300),
            Settings.HEIGHT);
    private final Setting speed = new Setting(new Dial("Its autopilot: speed, km/h", 80, 600, 200), Settings.SPEED);

    /** An airliner's levers, each at first seen to by itself. */
    private final List<Setting> levers = List.of(new Setting(new Dial("An airliner's flaps", List.of(ITSELF, "up",
            "at their first place", "their second", "their third", "their fourth", "their fifth", "their sixth",
            "all down"), 0), Settings.FLAPS), new Setting(new Dial("An airliner's legs", List.of(ITSELF, "up", "down"),
                    0), Settings.LEGS), new Setting(new Dial("An airliner's spoilers", List.of(ITSELF, "shut",
                            "half open", "open"), 0), Settings.SPOILERS), new Setting(new Dial(
                                    "An airliner's brakes, by themselves", List.of("as it is flown", "gently",
                                            "middling", "hard", "hardest"), 0), Settings.BRAKES));

    private final Optional<Setting> to;

    /** With those to land on. */
    AirDials(final Strips strips) {
        this.to = strips.all().isEmpty() ? Optional.empty() : Optional.of(new Setting(new Dial(
                "A whole flight, by itself", Stream.concat(Stream.of("begun by P"), strips
                        .landed().stream().map(way -> "to " + way.called())).toList(), 0), Settings.TO));
    }

    /** What an autopilot is set to: nothing, till its dial is moved. */
    private static final class Setting {

        private final Dial dial;
        private final String word;
        private final long first;
        private boolean moved;

        Setting(final Dial dial, final String word) {
            this.dial = dial;
            this.word = word;
            this.first = Math.round(dial.value());
        }

        private void held(final List<String> held) {
            final long now = Math.round(dial.value());
            moved |= now != first;
            if (moved) {
                held.add(word + now);
            }
        }
    }

    /** All of them, in the order they are shown. */
    List<Dial> dials() {
        return Stream.concat(to.stream().map(one -> one.dial), Stream.of(heading.dial, height.dial, speed.dial, hop,
                slung, hand, engine, tail, ground, up, round, pad)).flatMap(dial -> dial == engine ?
                        Stream.concat(levers .stream().map(one -> one.dial), Stream.of(dial)) :
                                Stream.of(dial)).toList();
    }

    /** What a step holds for them; nothing for what is left as it is to begin with. */
    List<String> held() {
        final List<String> held = new ArrayList<>(new Help(ground.step(), up.step(), round.step()).held());
        if (engine.step() > 0) {
            held.add(engine.step() == 1 ? Aloft.ENGINE_OFF : engine.step() == LIFTING ? Aloft.LIFTING_OFF :
                    Aloft.ONE_OFF + (engine.step() - 2));
        }
        if (tail.step() > 0) {
            held.add(Aloft.TAIL_OFF);
        }
        if (slung.step() > 0) {
            held.add(Loaded.SLING + slung.step());
        }
        if (hop.step() > 0) {
            held.add(Hop.FAR + hop.step());
        }
        if (pad.step() > 0) {
            held.add(AirSticks.GAME);
        }
        if (hand.step() > 0) {
            held.add(Pilot.BY_HAND + hand.step());
        }
        List.of(heading, height, speed).forEach(one -> one.held(held));
        levers.forEach(one -> one.held(held));
        to.map(one -> one.dial.step()).filter(step -> step > 0).ifPresent(step -> held.add(Settings.TO + (step - 1)));
        return held;
    }
}
