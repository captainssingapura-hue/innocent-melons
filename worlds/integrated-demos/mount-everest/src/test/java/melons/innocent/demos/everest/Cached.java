package melons.innocent.demos.everest;

import melons.innocent.grounds.real.KeptLand;

/** Whether the leaves Everest's land is made of are kept on this computer. */
record Cached() {

    boolean has() {
        return new KeptLand(new EverestLand().place()).had();
    }
}
