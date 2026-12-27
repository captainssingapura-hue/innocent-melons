package melons.innocent.powertrain.petrol;

import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** That every part of every engine is closed, and so weighs something, and the same wherever it stands. */
class ClosedEnginesTest {

    @Test
    void everyPartClosed() {
        final List<String> open = new ArrayList<>();
        for (final EngineFigures engine : engines()) {
            for (final Part part : parts(engine)) {
                final long edges = new Closing().open(part.form());
                if (edges > 0) {
                    open.add(part.name() + " along " + edges);
                }
            }
        }
        assertEquals(List.of(), open);
    }

    @Test
    void everyHeadWeighsWhatOneDoes() {
        for (final EngineFigures engine : engines()) {
            for (final Part part : parts(engine)) {
                if (part.name().contains("cylinder head") && !part.is(new EngineParts.HeadCover())) {
                    final double weighs = new Weighing().kilograms(part) / engine.perBank();
                    assertTrue(weighs > 1 && weighs < 7, part.name() + " a cylinder: " + weighs);
                }
            }
        }
    }

    private List<EngineFigures> engines() {
        final List<EngineFigures> all = new ArrayList<>(new EngineRange().all());
        all.add(new TruckEngines().v8());
        return all;
    }

    private List<Part> parts(final EngineFigures engine) {
        return new Assembly(new EngineInternals(engine).platform(true)).assembled().placed().keySet().stream()
                .map(p -> p.part()).toList();
    }
}
