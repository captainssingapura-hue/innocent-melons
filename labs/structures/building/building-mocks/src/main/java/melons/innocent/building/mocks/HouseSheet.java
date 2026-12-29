package melons.innocent.building.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What a low house is, in figures: an oblong of walls under a pitched roof whose ridge lies along it. In centimetres.
 *
 * @param wide  how far across it is
 * @param deep  how long it is, along its ridge
 * @param eaves how high its walls are
 * @param ridge how high its ridge is
 * @param walls the colour its walls are painted
 * @param roof  the colour its roof is
 */
public record HouseSheet(double wide, double deep, double eaves, double ridge, Vec3 walls, Vec3 roof) {
}
