package com.itsmavey.guitoolkit.spigot;

import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BuildFilesTest {

    private static final Path ROOT = Paths.get("..");

    @Test
    public void spigotIsTheOnlyRepositoryBesideMavenCentral() throws Exception {
        List<String> addresses = new ArrayList<>();
        for (Element project : projects()) {
            for (Element repositories : children(project, "repositories")) {
                for (Element repository : children(repositories, "repository")) {
                    addresses.add(text(repository, "url"));
                }
            }
        }

        assertEquals(Collections.singletonList("https://hub.spigotmc.org/nexus/content/groups/public/"), addresses);
    }

    @Test
    public void everyArtifactIsNamedAfterTheToolkit() throws Exception {
        for (Element project : projects()) {
            String name = text(project, "artifactId");
            assertTrue(name, name.equals("guitoolkit") || name.startsWith("guitoolkit-"));
        }
    }

    private static List<Element> projects() throws Exception {
        Element parent = read(ROOT);
        List<Element> projects = new ArrayList<>(Collections.singletonList(parent));
        for (Element module : children(children(parent, "modules").get(0), "module")) {
            projects.add(read(ROOT.resolve(module.getTextContent())));
        }
        return projects;
    }

    private static Element read(Path directory) throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(directory.resolve("pom.xml").toFile()).getDocumentElement();
    }

    private static String text(Element parent, String name) {
        return children(parent, name).get(0).getTextContent();
    }

    private static List<Element> children(Element parent, String name) {
        List<Element> children = new ArrayList<>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node.getNodeName().equals(name)) {
                children.add((Element) node);
            }
        }
        return children;
    }
}
