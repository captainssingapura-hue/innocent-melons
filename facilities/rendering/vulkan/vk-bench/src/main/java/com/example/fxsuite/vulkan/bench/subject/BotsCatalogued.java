package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Figures;
import melons.innocent.core.posture.Biped;

import java.util.List;
import java.util.function.Supplier;

/** The figures of boxes and balls that try out a walk, for the catalogue: each posed as its engine has it. */
public record BotsCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(bot("bot, a man", "Man bot", "The walks' own figure, a man of 1.88 m, gilt.", Bot::new),
                bot("bot, a woman", "Woman bot", "The same as a woman of 1.70 m, in rose.", () -> new Bot(Build.WOMAN)),
                bot("gun bot", "Gun bot", "A bot's legs and hips with a gun on a ring over them, and no arms.",
                        GunBot::new),
                new Entry("courier", new Named<>(new Figures.TwoLegged(), "Courier"), "The first figure there was,"
                        + " drawn of the engine's own few pieces.").giving(Gives.PARTS, Courier.class, Courier::new)
                        .giving(Gives.STATES, Courier.class, Courier::new));
    }

    private Entry bot(final String name, final String title, final String said,
                      final Supplier<? extends Avatar<?, Biped, ?>> made) {
        return new Entry(name, new Named<>(new Figures.TwoLegged(), title), said).giving(Gives.SHEET, Biped.class,
                () -> made.get().sizes()).giving(Gives.PARTS, Avatar.class, made).giving(Gives.STATES, Avatar.class,
                        made);
    }
}
