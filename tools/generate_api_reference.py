#!/usr/bin/env python3
"""Generate docs/08-api-reference.md from the weaver-girl-api jar.

Mechanical on purpose: a hand-written index drifts from the contract the moment a method is
added. Run it after changing weaver-girl.version in pom.xml.

Usage:
  python3 tools/generate_api_reference.py [--jar PATH] [--output PATH]

Defaults: the newest weaver-girl-api-*.jar in ~/.m2, writing docs/08-api-reference.md.
"""

import argparse
import glob
import os
import re
import subprocess
import sys
import zipfile

PREFIX = "com.github.cc11001100.weavergirl.api."

# The annotation contract is a separate artifact (weaver-girl-annotation) that plugin authors also
# compile against. Listing it here keeps the reference complete: an agent grepping for @WeaveClass
# finds the exact signature, and the annotation module is the second half of the plugin contract.
ANNOTATION_PREFIX = "com.github.cc11001100.weavergirl.annotation."

ANNOTATION_MODULE = "weaver-girl-annotation"


def repository_root():
    """The local Maven repository to read from: --repository, $MAVEN_REPO, or ~/.m2/repository."""
    explicit = os.environ.get("MAVEN_REPO")
    if explicit:
        return explicit
    return os.path.expanduser("~/.m2/repository")


def find_default_jar():
    repo = repository_root()
    pattern = os.path.join(repo, "io/github/cc11001100/weaver-girl-api/*/weaver-girl-api-*.jar")
    candidates = [
        path for path in glob.glob(pattern)
        if not path.endswith("-sources.jar") and not path.endswith("-javadoc.jar")
    ]
    if not candidates:
        return None
    return sorted(candidates, key=os.path.getmtime)[-1]


def class_names(jar, prefix=PREFIX):
    """Every public-contract class name in the jar, outer types first."""
    names = []
    with zipfile.ZipFile(jar) as archive:
        for entry in archive.namelist():
            if not entry.endswith(".class") or not entry.startswith(prefix.replace(".", "/")):
                continue
            if entry.endswith("module-info.class"):
                continue
            name = entry[:-len(".class")].replace("/", ".")
            if "$" in name:
                continue
            names.append(name)
    return sorted(names)


def contract_nested_types(jar, prefix=PREFIX):
    """Nested types that are part of the contract: public builders, enums, functional interfaces."""
    names = []
    with zipfile.ZipFile(jar) as archive:
        for entry in archive.namelist():
            if not entry.endswith(".class") or not entry.startswith(prefix.replace(".", "/")):
                continue
            name = entry[:-len(".class")].replace("/", ".")
            if "$" not in name:
                continue
            simple = name.split("$")[-1]
            # Anonymous classes, lambdas and private holder/adapter types are not contract surface.
            if re.match(r"[0-9]", simple) or simple.startswith("$$Lambda"):
                continue
            if simple.startswith("_") or not simple[:1].isupper():
                continue
            names.append(name)
    return sorted(names)


def javap(jar, name, classpath=None):
    try:
        result = subprocess.run(
            ["javap", "-public", "-classpath", classpath or jar, name],
            capture_output=True, text=True, check=True)
        return result.stdout.strip()
    except subprocess.CalledProcessError as error:
        return "// javap failed for %s\n// %s" % (name, error.stderr.strip())


def is_public_type(signature):
    """javap prints a package-private type without the `public` modifier; only those are contract."""
    for line in signature.splitlines():
        stripped = line.strip()
        if stripped.startswith(("public ", "protected ")):
            return True
        if stripped.startswith(("class ", "interface ", "enum ", "final class ", "abstract class ")):
            return False
    return False


def find_sibling(jar, artifact):
    """The jar for `artifact` in the same local repository as the API jar, or None.

    An API jar at `<repo>/io/github/cc11001100/weaver-girl-api/<version>/` has its siblings at
    `<repo>/io/github/cc11001100/<artifact>/<version>/`, not beside it. Walk up to the group
    directory, then search by artifact name.
    """
    # <repo>/io/github/cc11001100/weaver-girl-api/<version>/weaver-girl-api-<version>.jar
    group_dir = os.path.dirname(os.path.dirname(os.path.dirname(jar)))
    pattern = os.path.join(group_dir, artifact, "*", "%s-*.jar" % artifact)
    candidates = [
        path for path in glob.glob(pattern)
        if not path.endswith("-sources.jar") and not path.endswith("-javadoc.jar")
    ]
    if candidates:
        return sorted(candidates)[-1]
    # Also accept a jar sitting beside the API jar (a flat tool directory).
    flat = os.path.join(os.path.dirname(jar), "%s-*.jar" % artifact)
    candidates = [
        path for path in glob.glob(flat)
        if not path.endswith("-sources.jar") and not path.endswith("-javadoc.jar")
    ]
    return sorted(candidates)[-1] if candidates else None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--jar", help="path to weaver-girl-api-<version>.jar")
    parser.add_argument("--annotation-jar", help="path to weaver-girl-annotation-<version>.jar")
    parser.add_argument("--repository", help="local Maven repository to read from (default $MAVEN_REPO or ~/.m2/repository)")
    parser.add_argument("--output")
    args = parser.parse_args()
    if args.repository:
        os.environ["MAVEN_REPO"] = args.repository

    repo_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    jar = args.jar or find_default_jar()
    if not jar or not os.path.isfile(jar):
        print("weaver-girl-api jar not found; pass --jar or run 'mvn -DskipTests install' in the "
              "core repository", file=sys.stderr)
        return 1
    output = args.output or os.path.join(repo_root, "docs", "08-api-reference.md")

    annotation_jar = args.annotation_jar or find_sibling(jar, ANNOTATION_MODULE)
    # javap resolves a class's members from its own jar; annotation types reference nothing outside
    # the JDK, so the annotation jar alone is enough, but the full classpath keeps the call uniform.
    classpath = jar if annotation_jar is None else jar + os.pathsep + annotation_jar

    outer = class_names(jar)
    nested = contract_nested_types(jar)
    # Package = everything up to the last dot of the outer type. A nested type belongs to the
    # package of the type that declares it.
    packages = {}
    for name in outer:
        packages.setdefault(name.rsplit(".", 1)[0], []).append(name)
    nested_by_pkg = {}
    for name in nested:
        outer_part = name.split("$")[0]
        nested_by_pkg.setdefault(outer_part.rsplit(".", 1)[0], []).append(name)

    lines = []
    add = lines.append
    add("# weaver-girl-api and weaver-girl-annotation — full signature reference")
    add("")
    add("Generated from `%s`%s" % (os.path.basename(jar),
           "" if annotation_jar is None else " and `%s`" % os.path.basename(annotation_jar)))
    add("by `tools/generate_api_reference.py`.")
    add("Do not edit by hand: re-run the script after changing `weaver-girl.version` in `pom.xml`.")
    add("")
    add("This page is the exhaustive index of the plugin contract: every public type in")
    add("`weaver-girl-api` (and the separate `weaver-girl-annotation` module), with every public member")
    add("exactly as the compiler sees it. The package guides (`docs/01-plugin-contract.md` through")
    add("`docs/07-taint-iast.md`) say what the members *mean* and which ones to prefer; grep this page")
    add("when a guide does not answer the question.")
    add("")
    add("`javap -public` output is used verbatim, so a few generic parameters appear erased")
    add("(`java.lang.String` instead of `String`) and nested types print as `Outer$Inner`.")
    add("")
    add("## Packages")
    add("")
    add("| Package | Types |")
    add("| --- | --- |")
    for pkg in sorted(packages):
        count = len(packages[pkg]) + len(nested_by_pkg.get(pkg, []))
        add("| `%s` | %d |" % (pkg, count))
    add("")

    for pkg in sorted(packages):
        add("## `%s`" % pkg)
        add("")
        for name in packages[pkg]:
            signature = javap(jar, name, classpath)
            if not is_public_type(signature):
                continue
            add("### `%s`" % name.replace(PREFIX, ""))
            add("")
            add("```java")
            add(signature)
            add("```")
            add("")
        for name in nested_by_pkg.get(pkg, []):
            signature = javap(jar, name, classpath)
            if not is_public_type(signature):
                continue
            add("### `%s`" % name.replace(PREFIX, ""))
            add("")
            add("```java")
            add(signature)
            add("```")
            add("")

    if annotation_jar and os.path.isfile(annotation_jar):
        add("## `com.github.cc11001100.weavergirl.annotation`")
        add("")
        add("The annotation contract, shipped as `%s` (separate from `weaver-girl-api`). A plugin that"
            % os.path.basename(annotation_jar))
        add("uses `@WeaveClass` aspects compiles against it with `<scope>provided</scope>`; the runtime")
        add("`annotation-scan` capability turns each annotated method into an interceptor definition.")
        add("See [09-matching.md](09-matching.md) and `DemoAnnotatedAspect`.")
        add("")
        ann_outer = class_names(annotation_jar, ANNOTATION_PREFIX)
        for name in ann_outer:
            signature = javap(annotation_jar, name, classpath)
            if not is_public_type(signature):
                continue
            add("### `%s`" % name.replace(ANNOTATION_PREFIX, ""))
            add("")
            add("```java")
            add(signature)
            add("```")
            add("")
    else:
        add("## `com.github.cc11001100.weavergirl.annotation`")
        add("")
        add("Not included: pass `--annotation-jar` (or leave a `weaver-girl-annotation` jar next to the")
        add("`weaver-girl-api` jar) to add the separate annotation contract to this page.")
        add("")

    os.makedirs(os.path.dirname(output), exist_ok=True)
    with open(output, "w", encoding="utf-8") as handle:
        handle.write("\n".join(lines) + "\n")
    print("Wrote %s (%d lines)" % (output, len(lines)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
