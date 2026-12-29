package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.works.under.Slab;
import melons.innocent.road.sections.dressing.Guard;

import java.util.ArrayList;
import java.util.List;

/**
 * The wall under a fence beyond an edge of a part of a road, as its specification has it: as thick at its top as at
 * its foot.
 *
 * @param said   it and its fence
 * @param beside where it stands
 * @param deep   how far down it goes under the pavement's edge
 */
record Walling(Guard.Fenced said, Beside beside, double deep) implements Guarding {

    private Slab slab() {
        return new Slab(beside.strip(0, said.wide(), said.wall()), beside.strip(0, said.wide(), -deep));
    }

    @Override
    public List<List<Cast>> casts() {
        return slab().casts();
    }

    @Override
    public Sheet faces() {
        final Cover concrete = new Cover(new Materials.Concrete());
        final List<Patch> patches = new ArrayList<>(slab().over(concrete).patches());
        patches.addAll(slab().sides(concrete).patches());
        return new Sheet(patches, concrete);
    }
}
