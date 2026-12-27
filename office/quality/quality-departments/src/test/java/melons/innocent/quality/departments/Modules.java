package melons.innocent.quality.departments;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Every module there is a pom of here, whether it is built with the rest or by itself. */
record Modules(List<Module> all) {

    /** Those of the checkout this is run in. */
    Modules() {
        this(new Checkout().modules());
    }

    /** Each use of one by another that its department may not make, said in a line, in order. */
    List<String> againstTheRules() {
        final Map<String, Module> named = all.stream().collect(Collectors.toMap(Module::fullName,
                Function.identity()));
        return all.stream().flatMap(one -> one.uses().stream().map(named::get).filter(Objects::nonNull).filter(used ->
                !one.department().mayUse(used.department())).map(one::using)).distinct().sorted().toList();
    }

    /**
     * What is of ours, by its group's name, that one of these needs and none of these is, said in a line, in order: it
     * would be had from whatever was once put in the machine's Maven folder, if anything was.
     */
    List<String> builtElsewhere() {
        final Set<String> here = all.stream().map(Module::fullName).collect(Collectors.toSet());
        return all.stream().flatMap(one -> one.needs().filter(used -> ours(used) && !here.contains(used)).map(
                used -> one.name() + " -> " + used)).distinct().sorted().toList();
    }

    private boolean ours(final String fullName) {
        return fullName.startsWith("melons.innocent") || fullName.startsWith("com.example.fxsuite");
    }

    /** Where the poms are. */
    private record Checkout(Path top) {

        /** The one this is run in: the nearest folder up that has the facilities' and the office's in it. */
        Checkout() {
            this(Stream.iterate(Path.of("").toAbsolutePath(), Objects::nonNull, Path::getParent).filter(at ->
                    Files.isDirectory(at.resolve("facilities")) && Files.isDirectory(at.resolve("office"))).findFirst()
                    .orElseThrow(() -> new IllegalStateException("this is not run inside the engine's folder")));
        }

        /** What has a pom, but for the top itself. */
        List<Module> modules() {
            final List<Module> found = new ArrayList<>();
            try {
                Files.walkFileTree(top, new SimpleFileVisitor<>() {

                    @Override
                    public FileVisitResult preVisitDirectory(final Path at, final BasicFileAttributes about) {
                        final String name = at.getFileName().toString();
                        if (!at.equals(top) && (name.startsWith(".") || name.equals("src") || name.equals("target"))) {
                            return FileVisitResult.SKIP_SUBTREE;
                        }
                        if (!at.equals(top) && Files.exists(at.resolve("pom.xml"))) {
                            found.add(module(at));
                        }
                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (final IOException failed) {
                throw new UncheckedIOException("the modules could not be looked for in " + top, failed);
            }
            return found;
        }

        private Module module(final Path at) {
            final Pom pom = new Pom(at.resolve("pom.xml"));
            return new Module(pom.name(), pom.fullName(), new Department(top.relativize(at)), pom.uses(),
                    pom.parent());
        }
    }
}
