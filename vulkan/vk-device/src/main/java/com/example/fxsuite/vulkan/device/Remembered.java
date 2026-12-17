package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.shade.Shader;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;

/**
 * A compiler that compiles nothing twice. Compiling is nearly all of what a look takes to make ready, some seventh of a
 * second, and two shaders with the same words in them are the same shader, whoever made them and for whatever.
 */
final class Remembered implements Compiler {

    private final Compiler compiler;
    private final Map<Shader, ByteBuffer> all = new HashMap<>();

    /** What {@code compiler} compiles, each shader once. */
    Remembered(final Compiler compiler) {
        this.compiler = compiler;
    }

    @Override
    public ByteBuffer compiled(final Shader shader) {
        // each who asks has a view of their own, since reading one through moves it on
        return all.computeIfAbsent(shader, compiler::compiled).asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN)
                .rewind();
    }
}
