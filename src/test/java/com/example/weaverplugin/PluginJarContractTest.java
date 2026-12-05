package com.example.weaverplugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Mechanical checks of the rules a product must not break: the two META-INF lists agree, every
 * listed plugin class is compiled, the jar carries no second copy of the agent, and no main-scope
 * source references {@code weaver-girl-core}.
 *
 * <p>These fail silently at runtime if broken — a plugin missing from the capabilities file stops
 * matching {@code disabledPlugins}; a bundled {@code weaver-girl-api} defeats parent-first delegation;
 * a main-scope reference to core ties the product to internals that move between versions. A test
 * is the only thing that catches them before the jar ships.
 *
 * <p>Reads {@code target/classes} and the source tree, so it runs as part of {@code mvn verify}.
 */
class PluginJarContractTest {

  private static final String SERVICES =
      "META-INF/services/com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin";
  private static final String CAPABILITIES = "META-INF/weavergirl-capabilities";

  /** Packages a main-scope class must never reference. */
  private static final String[] FORBIDDEN_MAIN_REFERENCES = {
    "com.github.cc11001100.weavergirl.core", "com.github.cc11001100.weavergirl.weave"
  };

  @Test
  void everyServiceClassIsCompiled() throws IOException {
    List<String> classes = readLines(SERVICES);
    for (String className : classes) {
      String resource = className.replace('.', '/') + ".class";
      assertTrue(
          PluginJarContractTest.class.getClassLoader().getResource(resource) != null,
          className + " is listed in " + SERVICES + " but is not on the classpath");
    }
  }

  @Test
  void everyServiceHasACapabilityEntry() throws IOException {
    Set<String> names = new LinkedHashSet<String>();
    for (String className : readLines(SERVICES)) {
      Object instance = instantiate(className);
      names.add(((com.github.cc11001100.weavergirl.api.plugin.WeaverPlugin) instance).name());
    }
    Set<String> capabilities = new LinkedHashSet<String>(readLines(CAPABILITIES));
    assertEquals(names, capabilities, "the service file and the capabilities file must list the same plugins");
  }

  @Test
  void thePluginDoesNotBundleTheAgentOrItsApi() throws IOException {
    URL apiClass =
        PluginJarContractTest.class
            .getClassLoader()
            .getResource("com/github/cc11001100/weavergirl/api/plugin/WeaverPlugin.class");
    assertTrue(apiClass != null, "the test needs the API on its classpath");
    // The URL must not be inside this plugin's own output directory; it comes from the testkit.
    String url = apiClass.toString();
    assertFalse(
        url.contains("weaver-girl-plugin-template/target/classes"),
        "the plugin output must not contain a copy of weaver-girl-api: " + url);
  }

  @Test
  void mainSourcesDoNotReferenceCore() throws IOException {
    Path main = Paths.get("src/main/java");
    if (!Files.isDirectory(main)) {
      // Maven runs tests with the module directory as the working directory; guard anyway.
      return;
    }
    List<String> violations = new ArrayList<String>();
    Files.walk(main)
        .filter(path -> path.toString().endsWith(".java"))
        .forEach(
            path -> {
              try {
                String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                for (String forbidden : FORBIDDEN_MAIN_REFERENCES) {
                  if (text.contains(forbidden)) {
                    violations.add(main.relativize(path) + " references " + forbidden);
                  }
                }
              } catch (IOException e) {
                violations.add(path + ": " + e.getMessage());
              }
            });
    assertTrue(
        violations.isEmpty(),
        "main-scope code must not reference core: a plugin depends on weaver-girl-api only. "
            + violations);
  }

  private static List<String> readLines(String resource) throws IOException {
    InputStream stream = PluginJarContractTest.class.getClassLoader().getResourceAsStream(resource);
    assertTrue(stream != null, "missing resource " + resource);
    List<String> lines = new ArrayList<String>();
    BufferedReader reader =
        new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
    try {
      String line;
      while ((line = reader.readLine()) != null) {
        String trimmed = line.trim();
        if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
          lines.add(trimmed);
        }
      }
    } finally {
      reader.close();
    }
    return lines;
  }

  private static Object instantiate(String className) {
    try {
      return Class.forName(className, true, PluginJarContractTest.class.getClassLoader())
          .getDeclaredConstructor()
          .newInstance();
    } catch (ReflectiveOperationException e) {
      throw new AssertionError("cannot instantiate listed plugin " + className, e);
    }
  }
}
