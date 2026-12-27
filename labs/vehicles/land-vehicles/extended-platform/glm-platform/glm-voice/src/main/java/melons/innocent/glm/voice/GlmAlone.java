package melons.innocent.glm.voice;

import melons.innocent.extended.alone.EngineAlone;
import melons.innocent.extended.alone.EngineRuns;
import melons.innocent.glm.alone.Blowing;
import melons.innocent.glm.alone.BlownRuns;
import melons.innocent.glm.alone.PetrolAlone;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Turbocharger;

/**
 * Each engine of the GLM's range by itself: its parts, how hard it pulls ({@link CarPulls}) and what it sounds like
 * ({@link CarVoice}); the V6 as the rides hear it ({@link V6Voice}), and the motorcycle's twin ({@link TwinRuns}).
 */
public enum GlmAlone {
    TWIN("The motorcycle's V twin"),
    FOUR("The car's four"),
    FLAT_FOUR("The car's flat four"),
    FIVE("The car's five"),
    SIX("The car's V6"),
    FLAT_SIX("The car's flat six"),
    EIGHT("The car's V8"),
    TWELVE("The car's V12");

    private final String title;

    GlmAlone(final String title) {
        this.title = title;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** Its figures. */
    public EngineFigures figures() {
        final EngineRange range = new EngineRange();
        return switch (this) {
            case TWIN -> range.v2();
            case FOUR -> range.l4();
            case FLAT_FOUR -> range.b4();
            case FIVE -> range.l5();
            case SIX -> range.v6();
            case FLAT_SIX -> range.b6();
            case EIGHT -> range.v8();
            case TWELVE -> range.v12();
        };
    }

    /** How it runs. */
    public EngineRuns<?> runs() {
        final CarPulls pulls = new CarPulls();
        return switch (this) {
            case TWIN -> new TwinRuns().runs();
            case FOUR -> new CarVoice(title, figures(), pulls.four()).middle(380, 0.018, 6, 1_600);
            case FLAT_FOUR -> new CarVoice(title, figures(), pulls.flatFour()).behind(35, 80, 1_950);
            case FIVE -> new CarVoice(title, figures(), pulls.five()).middle(390, 0.020, 6.4, 1_700);
            case SIX -> new BlownRuns(title, pulls.six(), new V6Voice().turbocharged(new Turbine(0.35)),
                    new Turbocharger(CarVoice.WHISTLES, CarVoice.DUMPS), new Blowing(1_000, 1_370));
            case FLAT_SIX -> new CarVoice(title, figures(), pulls.flatSix()).behind(35, 35, 1_950);
            case EIGHT -> new CarVoice(title, figures(), pulls.eight()).middle(390, 0.030, 7, 1_700);
            case TWELVE -> new CarVoice(title, figures(), pulls.twelve()).freely();
        };
    }

    /** With its parts. */
    public EngineAlone<?> alone() {
        return with(runs());
    }

    private <S> EngineAlone<S> with(final EngineRuns<S> runs) {
        return new PetrolAlone<>(figures(), runs);
    }
}
