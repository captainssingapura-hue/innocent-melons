package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Usual;
import com.example.fxsuite.existence.Figures;
import com.example.fxsuite.vulkan.bench.subject.Avatar;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.moves.Long;

import java.util.List;

/**
 * What is usual of each kind of figure, and what stands for any of that kind drawn in few pieces: on two legs the
 * walks' own bot, gold and titanium; on four the robot dog. A figure of finer make that brings no mock of its own has
 * the one of its kind.
 */
public record UsualFigures() {

    /** One of every kind there is. */
    public List<Entry> entries() {
        return List.of(
                new Entry("usual two legged", new Usual<>(new Figures.TwoLegged()), "What stands for any figure on two"
                        + " legs drawn in few pieces: the walks' own bot, 1.88 m, gold and titanium.")
                        .giving(Gives.SHEET, Biped.class, () -> new Bot().sizes())
                        .giving(Gives.MOCK, Avatar.class, Bot::new),
                new Entry("usual four legged", new Usual<>(new Figures.FourLegged()), "What stands for any figure on"
                        + " four legs drawn in few pieces: the robot dog.")
                        .giving(Gives.SHEET, Long.class, () -> new Long(1))
                        .giving(Gives.MOCK, Hound.class, () -> new Hound(1)));
    }
}
