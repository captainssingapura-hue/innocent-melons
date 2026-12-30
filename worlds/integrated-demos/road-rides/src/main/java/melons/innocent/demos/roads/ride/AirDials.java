package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.bench.Dial;

/**
 * What of an aircraft is set in the console: how much is done for whoever flies it, how a controller's sticks are
 * taken, whether its engine runs, and what an aeroplane's autopilot holds. Read by the steps, from one thread.
 */
final class AirDials {

    private final Dial engine = new Dial("An aircraft's engine", List.of("running", "failed"), 0);
    private final Dial ground = new Dial("Flown, over the ground", new Help(0, 0, 0).grounds(), 0);
    private final Dial up = new Dial("Flown, up and down", new Help(0, 0, 0).ups(), 0);
    private final Dial round = new Dial("Flown, turning", new Help(0, 0, 0).rounds(), 0);
    private final Dial pad = new Dial("A controller's sticks", List.of("as a drone's: left up, down and round",
            "as a game's: triggers up and down"), 0);
    private final Dial hand = new Dial("An aeroplane, by hand", List.of("As suits what flies it",
            "Let go it goes on level", "Let go it stays as it leans", "Its surfaces, no more"), 0);
    private final Setting heading = new Setting(new Dial("Its autopilot: heading, degrees", 0, 359, 0),
            Settings.HEADING);
    private final Setting height = new Setting(new Dial("Its autopilot: metres over where it began", 0, 3_000, 300),
            Settings.HEIGHT);
    private final Setting speed = new Setting(new Dial("Its autopilot: speed, km/h", 80, 600, 200), Settings.SPEED);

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
        return List.of(heading.dial, height.dial, speed.dial, hand, engine, ground, up, round, pad);
    }

    /** What a step holds for them; nothing for what is left as it is to begin with. */
    List<String> held() {
        final List<String> held = new ArrayList<>(new Help(ground.step(), up.step(), round.step()).held());
        if (engine.step() > 0) {
            held.add(Aloft.ENGINE_OFF);
        }
        if (pad.step() > 0) {
            held.add(AirSticks.GAME);
        }
        if (hand.step() > 0) {
            held.add(Pilot.BY_HAND + hand.step());
        }
        List.of(heading, height, speed).forEach(one -> one.held(held));
        return held;
    }
}
