package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * A surface's facing turned by how a height on it rises and falls from one pixel to the next: done to the way the
 * surface faces, where the point is from the eye, and the height there, in the measure the place is in. In the shader
 * the height's slope across the picture and down it is had from its neighbours' pixels, so nothing need say which
 * way along the surface is which; in Java's working there are no neighbours, and the facing is as it was.
 */
public enum Embossing implements Op {
    /** The one thing it does. */
    EMBOSSED;

    @Override
    public int size(final List<Integer> of) {
        if (!of.equals(List.of(3, 3, 1))) {
            throw new IllegalArgumentException(this + " is done to a facing, a place and a height, not " + of);
        }
        return 3;
    }

    @Override
    public double[] worked(final List<double[]> of) {
        final double[] faces = of.getFirst();
        final double length = Math.max(1e-12, Math.sqrt(faces[0] * faces[0] + faces[1] * faces[1] + faces[2]
                * faces[2]));
        return new double[] {faces[0] / length, faces[1] / length, faces[2] / length};
    }

    @Override
    public String written(final List<String> of) {
        return "embossed(" + of.get(0) + ", " + of.get(1) + ", " + of.get(2) + ")";
    }

    /** The surface's own slope where the height's is laid on it, each had from a pixel's neighbours. */
    @Override
    public List<String> declared() {
        return List.of(
                "vec3 embossed(vec3 faces, vec3 from, float high) {",
                "    vec3 out_ = normalize(faces);",
                "    vec3 across = dFdx(from);",
                "    vec3 down = dFdy(from);",
                "    vec3 one = cross(down, out_);",
                "    vec3 other = cross(out_, across);",
                "    float whole = dot(across, one);",
                "    vec3 slope = sign(whole) * (dFdx(high) * one + dFdy(high) * other);",
                "    return normalize(abs(whole) * out_ - slope);",
                "}");
    }
}
