package com.example.fxsuite.avatar.build;

import com.example.fxsuite.avatar.sim.Demo;
import com.example.fxsuite.avatar.sim.Demos;
import com.example.fxsuite.avatar.sim.Play;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Each built-in demo played in its world: here, where the town and the wall towers are, for the simulation to be told. */
class EachDemoTest {

    @Test
    void eachDemoBuilds() {
        Town.tell();
        TowerMap.tell();
        for (final Demo demo : Demos.values()) {
            final Play play = Play.start(demo, false);
            assertFalse(play.damage().size() == 0, demo.name());
            assertEquals(demo.startYaw(), play.avatar().body().yaw(), 1e-9);
        }
    }
}
