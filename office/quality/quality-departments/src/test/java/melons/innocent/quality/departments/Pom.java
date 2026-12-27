package melons.innocent.quality.departments;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** What a module's pom says: what the module is called, and what it uses. */
final class Pom {

    private final Path file;
    private final Element project;

    Pom(final Path file) {
        this.file = file;
        try {
            this.project = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().parse(file.toFile())
                    .getDocumentElement();
        } catch (final IOException failed) {
            throw new UncheckedIOException("it could not be read: " + file, failed);
        } catch (final SAXException | ParserConfigurationException failed) {
            throw new IllegalStateException("it is no pom: " + file, failed);
        }
    }

    /** What the module is called, its group's name apart. */
    String name() {
        return text(project, "artifactId").orElseThrow(() -> new IllegalStateException("it has no name: " + file));
    }

    /** What the module is called in full, its group's name first. */
    String fullName() {
        return group() + ":" + name();
    }

    /** What it uses, in its code or in its tests, each by its full name. */
    List<String> uses() {
        return children(project, "dependencies").flatMap(all -> children(all, "dependency")).map(one ->
                known(text(one, "groupId").orElse("")) + ":" + known(text(one, "artifactId").orElse(""))).toList();
    }

    /** Whose child it is, by its full name, if it is one's. */
    Optional<String> parent() {
        return children(project, "parent").findFirst().map(one -> text(one, "groupId").orElse("") + ":"
                + text(one, "artifactId").orElse(""));
    }

    private String group() {
        return text(project, "groupId").or(() -> children(project, "parent").findFirst().flatMap(parent ->
                text(parent, "groupId"))).orElseThrow(() -> new IllegalStateException("it has no group: " + file));
    }

    /** {@code name} with its own group's put in. No other property is worked out, so none may be in a name. */
    private String known(final String name) {
        final String whole = name.replace("${project.groupId}", group());
        if (whole.contains("${")) {
            throw new IllegalStateException("what it uses is to be named outright, not as " + name + ": " + file);
        }
        return whole;
    }

    private Optional<String> text(final Element in, final String name) {
        return children(in, name).findFirst().map(Element::getTextContent).map(String::strip);
    }

    private Stream<Element> children(final Element in, final String name) {
        return Stream.iterate(in.getFirstChild(), one -> one != null, Node::getNextSibling).filter(
                Element.class::isInstance).map(Element.class::cast).filter(one -> one.getTagName().equals(name));
    }
}
